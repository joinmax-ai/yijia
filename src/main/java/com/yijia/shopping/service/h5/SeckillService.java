package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.service.DistributedLockService;
import com.yijia.shopping.dao.h5.SeckillActivityDao;
import com.yijia.shopping.dao.h5.SeckillOrderDao;
import com.yijia.shopping.dao.h5.SeckillProductDao;
import com.yijia.shopping.entity.admin.SeckillActivity;
import com.yijia.shopping.entity.h5.SeckillOrder;
import com.yijia.shopping.entity.admin.SeckillProduct;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 秒杀服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SeckillService {

    private final SeckillActivityDao activityDao;
    private final SeckillProductDao productDao;
    private final SeckillOrderDao orderDao;
    private final StringRedisTemplate redisTemplate;
    private final DistributedLockService lockService;

    // Redis Key前缀
    private static final String SECKILL_STOCK_KEY = "seckill:stock:";
    private static final String SECKILL_ORDER_KEY = "seckill:order:";
    private static final String SECKILL_MEMBER_KEY = "seckill:member:";

    /**
     * 预热秒杀库存到Redis
     */
    public void warmupStock(Long activityId) {
        List<SeckillProduct> products = productDao.selectList(
                new LambdaQueryWrapper<SeckillProduct>()
                        .eq(SeckillProduct::getActivityId, activityId)
                        .eq(SeckillProduct::getStatus, 1));

        for (SeckillProduct product : products) {
            String stockKey = SECKILL_STOCK_KEY + product.getId();
            redisTemplate.opsForValue().set(stockKey, String.valueOf(product.getStock()), 24, TimeUnit.HOURS);
            log.info("预热秒杀库存: productId={}, stock={}", product.getId(), product.getStock());
        }
    }

    /**
     * 定时预热即将款始的活动
     */
    @Scheduled(fixedRate = 60000) // 每分钟检
    public void scheduleWarmup() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime later = now.plusMinutes(5);

        List<SeckillActivity> activities = activityDao.selectList(
                new LambdaQueryWrapper<SeckillActivity>()
                        .eq(SeckillActivity::getStatus, 0) // 未开
                        .le(SeckillActivity::getStartTime, later)
                        .ge(SeckillActivity::getStartTime, now));

        for (SeckillActivity activity : activities) {
            warmupStock(activity.getId());
            log.info("预热活动库存: activityId={}, name={}", activity.getId(), activity.getName());
        }
    }

    /**
     * 获取当前进行中的秒杀活动
     */
    public List<SeckillActivity> getActiveActivities() {
        LocalDateTime now = LocalDateTime.now();
        return activityDao.selectList(
                new LambdaQueryWrapper<SeckillActivity>()
                        .le(SeckillActivity::getStartTime, now)
                        .ge(SeckillActivity::getEndTime, now)
                        .eq(SeckillActivity::getStatus, 1));
    }

    /**
     * 获取活动的秒款商品
     */
    public List<SeckillProduct> getActivityProducts(Long activityId) {
        List<SeckillProduct> products = productDao.selectList(
                new LambdaQueryWrapper<SeckillProduct>()
                        .eq(SeckillProduct::getActivityId, activityId)
                        .eq(SeckillProduct::getStatus, 1)
                        .orderByAsc(SeckillProduct::getSort));

        // 从Redis获取实现时库存在
        for (SeckillProduct product : products) {
            String stockKey = SECKILL_STOCK_KEY + product.getId();
            String stock = redisTemplate.opsForValue().get(stockKey);
            if (stock != null) {
                product.setStock(Integer.parseInt(stock));
            }
        }

        return products;
    }

    /**
     * 秒杀下单
     */
    @Transactional
    public SeckillResult seckill(Long memberId, Long seckillProductId, Integer quantity) {
        SeckillResult result = new SeckillResult();

        // 1. 获取秒杀商品
        SeckillProduct product = productDao.selectById(seckillProductId);
        if (product == null || product.getStatus() != 1) {
            result.setSuccess(false);
            result.setMessage("商品不存在或已下架");
            return result;
        }

        // 2. 检查活动状
        SeckillActivity activity = activityDao.selectById(product.getActivityId());
        if (activity == null) {
            result.setSuccess(false);
            result.setMessage("活动不存在");
            return result;
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(activity.getStartTime())) {
            result.setSuccess(false);
            result.setMessage("活动尚未开始");
            return result;
        }
        if (now.isAfter(activity.getEndTime())) {
            result.setSuccess(false);
            result.setMessage("活动已结束");
            return result;
        }

        // 3. 检查限制
        if (product.getLimitCount() > 0) {
            String memberKey = SECKILL_MEMBER_KEY + seckillProductId + ":" + memberId;
            String purchased = redisTemplate.opsForValue().get(memberKey);
            int alreadyPurchased = purchased != null ? Integer.parseInt(purchased) : 0;
            if (alreadyPurchased + quantity > product.getLimitCount()) {
                result.setSuccess(false);
                result.setMessage("超出限购数量，您已购 + alreadyPurchased + ");
                return result;
            }
        }

        // 4. Redis扣减库存（原子操作）
        String stockKey = SECKILL_STOCK_KEY + seckillProductId;
        Long remaining = redisTemplate.opsForValue().decrement(stockKey, quantity);

        if (remaining == null || remaining < 0) {
            // 库存不足，回
            redisTemplate.opsForValue().increment(stockKey, quantity);
            result.setSuccess(false);
            result.setMessage("库存不足");
            return result;
        }

        // 5. 创建秒杀订单
        String orderId = generateOrderId();
        SeckillOrder order = new SeckillOrder();
        order.setOrderId(orderId);
        order.setMemberId(memberId);
        order.setActivityId(activity.getId());
        order.setSeckillProductId(seckillProductId);
        order.setProductId(product.getProductId());
        order.setSkuId(product.getSkuId());
        order.setProductName(product.getProductName());
        order.setProductImage(product.getProductImage());
        order.setSeckillPrice(product.getSeckillPrice());
        order.setQuantity(quantity);
        order.setPayAmount(product.getSeckillPrice().multiply(new BigDecimal(quantity)));
        order.setStatus(0); // 待支
        order.setCreateTime(LocalDateTime.now());
        orderDao.insert(order);

        // 6. 更新购买记录
        if (product.getLimitCount() > 0) {
            String memberKey = SECKILL_MEMBER_KEY + seckillProductId + ":" + memberId;
            redisTemplate.opsForValue().increment(memberKey, quantity);
            redisTemplate.expire(memberKey, 24, TimeUnit.HOURS);
        }

        // 7. 更新数据库库存和款量（异步更新或定时同步）
        product.setStock(product.getStock() - quantity);
        product.setSoldCount(product.getSoldCount() + quantity);
        productDao.updateById(product);

        result.setSuccess(true);
        result.setMessage("秒杀成功");
        result.setOrderId(orderId);
        result.setPayAmount(order.getPayAmount());
        return result;
    }

    /**
     * 取消秒杀订单（未支付超时
     */
    @Transactional
    public void cancelOrder(String orderId) {
        SeckillOrder order = orderDao.selectOne(
                new LambdaQueryWrapper<SeckillOrder>().eq(SeckillOrder::getOrderId, orderId));

        if (order == null || order.getStatus() != 0) {
            return;
        }

        // 恢复库存在
        String stockKey = SECKILL_STOCK_KEY + order.getSeckillProductId();
        redisTemplate.opsForValue().increment(stockKey, order.getQuantity());

        // 恢复购买限制
        SeckillProduct product = productDao.selectById(order.getSeckillProductId());
        if (product != null && product.getLimitCount() > 0) {
            String memberKey = SECKILL_MEMBER_KEY + order.getSeckillProductId() + ":" + order.getMemberId();
            redisTemplate.opsForValue().decrement(memberKey, order.getQuantity());
        }

        // 更新订单状态,
        order.setStatus(2); // 已取
        orderDao.updateById(order);

        // 恢复数据库库存
        if (product != null) {
            product.setStock(product.getStock() + order.getQuantity());
            product.setSoldCount(product.getSoldCount() - order.getQuantity());
            productDao.updateById(product);
        }

        log.info("取消秒杀订单: orderId={}", orderId);
    }

    private String generateOrderId() {
        return "SK" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    @Data
    public static class SeckillResult {
        private boolean success;
        private String message;
        private String orderId;
        private BigDecimal payAmount;
    }
}
