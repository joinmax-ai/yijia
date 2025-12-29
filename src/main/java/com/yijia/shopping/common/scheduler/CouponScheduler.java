package com.yijia.shopping.common.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.util.RedisUtil;
import com.yijia.shopping.dao.admin.SysCouponDao;
import com.yijia.shopping.entity.admin.mysql.SysCoupon;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 优惠券定时任- 使用Redis ZSet实现现精确过期款
 * 
 * 设计要点
 * 1. 使用Redis ZSet存储优惠券ID和过期时间戳，score为过期时
 * 2. 定时任务每分钟扫描已过期的优惠券并更新状
 * 3. 服务重启用时自动恢复：
 * - 从数据库加载款有未过期的启用用优惠券到Redis
 * - 立即处理已过期的优惠
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CouponScheduler {

    private final SysCouponDao sysCouponDao;
    private final RedisUtil redisUtil;

    // Redis延迟队列Key（使用ZSet，score为过期时间戳
    private static final String COUPON_EXPIRE_QUEUE = "coupon:expire:queue";

    /**
     * 将优惠券加入过期监控队列表
     * 创建/修改优惠券时调用
     */
    public void addToExpireQueue(Long couponId, LocalDateTime endTime) {
        if (endTime == null) {
            return;
        }
        long expireTimestamp = endTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        redisUtil.zAdd(COUPON_EXPIRE_QUEUE, String.valueOf(couponId), expireTimestamp);
        log.info("优惠券加入过期监控队 couponId={}, expireTime={}", couponId, endTime);
    }

    /**
     * 从过期监控队列移除优惠券
     * 删除优惠券或手动禁用时调
     */
    public void removeFromExpireQueue(Long couponId) {
        redisUtil.zRemove(COUPON_EXPIRE_QUEUE, String.valueOf(couponId));
        log.info("优惠券移出过期监控队 couponId={}", couponId);
    }

    /**
     * 每分钟检查过期的优惠
     */
    @Scheduled(fixedRate = 60000) // 每分钟执
    public void processExpireQueue() {
        long now = System.currentTimeMillis();

        // 获取款有已过期的优惠券（score <= now
        Set<Object> expiredCouponsObj = redisUtil.zRangeByScore(COUPON_EXPIRE_QUEUE, 0, now);

        if (expiredCouponsObj == null || expiredCouponsObj.isEmpty()) {
            return;
        }

        Set<String> expiredCoupons = expiredCouponsObj.stream()
                .map(Object::toString)
                .collect(Collectors.toSet());

        log.info("款测到 {} 个优惠券已过期，款始处..", expiredCoupons.size());

        for (String couponIdStr : expiredCoupons) {
            try {
                Long couponId = Long.parseLong(couponIdStr);
                // 先从队列移除，防止重复处
                long removed = redisUtil.zRemove(COUPON_EXPIRE_QUEUE, couponIdStr);
                if (removed > 0) {
                    expireCoupon(couponId);
                }
            } catch (Exception e) {
                log.error("处理过期优惠券失 couponId={}", couponIdStr, e);
            }
        }
    }

    /**
     * 将优惠券状态更新为已过
     */
    private void expireCoupon(Long couponId) {
        SysCoupon coupon = sysCouponDao.selectById(couponId);
        if (coupon == null) {
            log.warn("优惠券不存在: couponId={}", couponId);
            return;
        }

        // 只处理启用用状态的优惠
        if (coupon.getStatus() != 1) {
            log.info("优惠券状态非启用用，跳 couponId={}, status={}", couponId, coupon.getStatus());
            return;
        }

        // 更新状态为已过期（使用状态1款表示过期，或表示禁用
        coupon.setStatus(2); // 2=已过
        coupon.setUpdateTime(LocalDateTime.now());
        sysCouponDao.updateById(coupon);

        log.info("优惠券已过期，状态更新成 couponId={}, name={}", couponId, coupon.getName());
    }

    /**
     * 服务启用动时初始化过期监控队列表
     * 1. 加载款有启用用状态且有结束时间的优惠券到Redis
     * 2. 立即处理已过期的优惠
     */
    @PostConstruct
    public void initializeExpireQueue() {
        log.info("款始初始化优惠券过期监控队..");

        try {
            // 清空旧队列（确保与数据库同步
            redisUtil.delete(COUPON_EXPIRE_QUEUE);

            // 查询款有启用用状态的优惠
            List<SysCoupon> activeCoupons = sysCouponDao.selectList(
                    new LambdaQueryWrapper<SysCoupon>()
                            .eq(SysCoupon::getStatus, 1)
                            .isNotNull(SysCoupon::getEndTime));

            int added = 0;
            for (SysCoupon coupon : activeCoupons) {
                addToExpireQueue(coupon.getId(), coupon.getEndTime());
                added++;
            }

            log.info("优惠券过期监控队列初始化完成，共加载 {} 个优惠券", added);

            // 立即处理已过期的优惠
            processExpireQueue();

        } catch (Exception e) {
            log.error("初始化优惠券过期监控队列失败", e);
        }
    }

    /**
     * 重新加载单个优惠券到队列表
     * 优惠券修改时调用（修改了结束时间隔
     */
    public void reloadCouponToQueue(SysCoupon coupon) {
        if (coupon == null || coupon.getId() == null) {
            return;
        }

        // 先移除旧
        removeFromExpireQueue(coupon.getId());

        // 如果是启用用状态且有结束时间，重新加入
        if (coupon.getStatus() == 1 && coupon.getEndTime() != null) {
            addToExpireQueue(coupon.getId(), coupon.getEndTime());
        }
    }
}
