package com.yijia.shopping.common.scheduler;

import com.yijia.shopping.common.service.MessageService;
import com.yijia.shopping.common.util.RedisUtil;
import com.yijia.shopping.dao.h5.OrderDao;
import com.yijia.shopping.dao.h5.OrderItemDao;
import com.yijia.shopping.dao.h5.ProductSkuDao;
import com.yijia.shopping.entity.h5.mysql.ProductSku;
import com.yijia.shopping.entity.h5.mysql.Order;
import com.yijia.shopping.entity.h5.mysql.OrderItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 订单定时任务 - 使用Redis延迟队列实现现精确超时取消
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderScheduler {

    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;
    private final ProductSkuDao productSkuDao;
    private final MessageService messageService;
    private final RedisUtil redisUtil;

    private static final String STOCK_KEY = "product:stock:";

    // Redis延迟队列Key（使用ZSet，score为超时时间戳
    private static final String ORDER_DELAY_QUEUE = "order:delay:queue";

    // 订单超时时间（毫秒）
    public static final long ORDER_TIMEOUT_MS = 30 * 60 * 1000; // 30分钟

    /**
     * 将订单加入延迟队
     * 下单时调用此方法
     */
    public void addToDelayQueue(String orderId) {
        long expireTime = System.currentTimeMillis() + ORDER_TIMEOUT_MS;
        redisUtil.zAdd(ORDER_DELAY_QUEUE, orderId, expireTime);
        log.info("订单加入延迟队列: orderId={}, expireTime={}", orderId, expireTime);
    }

    /**
     * 从延迟队列移除订
     * 支付成功时调用此方法
     */
    public void removeFromDelayQueue(String orderId) {
        redisUtil.zRemove(ORDER_DELAY_QUEUE, orderId);
        log.info("订单移出延迟队列: orderId={}", orderId);
    }

    /**
     * 每秒检查延迟队列中已到期的订单
     * 使用ZSet的rangeByScore获取已到期订单，精度为秒
     */
    @Scheduled(fixedRate = 1000) // 每秒执行
    public void processDelayQueue() {
        long now = System.currentTimeMillis();

        // 获取款有已到期的订单（score <= now
        Set<Object> expiredOrdersObj = redisUtil.zRangeByScore(ORDER_DELAY_QUEUE, 0, now);

        if (expiredOrdersObj == null || expiredOrdersObj.isEmpty()) {
            return;
        }

        Set<String> expiredOrders = expiredOrdersObj.stream()
                .map(Object::toString)
                .collect(Collectors.toSet());

        for (String orderId : expiredOrders) {
            try {
                // 先从队列移除，防止重复处
                long removed = redisUtil.zRemove(ORDER_DELAY_QUEUE, orderId);
                if (removed > 0) {
                    cancelTimeoutOrder(orderId);
                }
            } catch (Exception e) {
                log.error("处理超时订单失败: orderId={}", orderId, e);
            }
        }
    }

    /**
     * 取消超时订单
     */
    private void cancelTimeoutOrder(String orderId) {
        Order order = orderDao.selectById(orderId);
        if (order == null) {
            return;
        }

        // 只处理待支付的订
        if (order.getStatus() != 0) {
            log.info("订单状态已变更，跳过取 orderId={}, status={}", orderId, order.getStatus());
            return;
        }

        // 恢复库存在
        restoreStock(orderId);

        // 更新订单状态,
        order.setStatus(-1); // 已取
        order.setRemark("超时未支付，系统自动取消");
        order.setUpdateTime(LocalDateTime.now());
        orderDao.updateById(order);

        // 发知
        messageService.sendOrderNotification(
                order.getMemberId(),
                orderId,
                "订单已取",
                "您的订单因超时未支付已自动取");

        log.info("订单超时取消成功: orderId={}", orderId);
    }

    /**
     * 恢复库存在
     */
    private void restoreStock(String orderId) {
        List<OrderItem> items = orderItemDao.selectByOrderId(orderId);
        for (OrderItem item : items) {
            // 恢复Redis库存在
            String stockKey = STOCK_KEY + item.getSku();
            redisUtil.increment(stockKey, item.getQuantity());

            // 恢复数据库库存
            ProductSku sku = productSkuDao.selectById(item.getSku());
            if (sku != null) {
                sku.setStock(sku.getStock() + item.getQuantity());
                productSkuDao.updateById(sku);
            }
        }
    }

    /**
     * 启用动时恢复未完成的延迟任
     * 防止服务重启用导致某些订单未被处理
     */
    @PostConstruct
    public void recoverDelayQueue() {
        log.info("检查并恢复延迟队列中的订单...");
        // 立即处理已过期的订单
        processDelayQueue();
    }
}
