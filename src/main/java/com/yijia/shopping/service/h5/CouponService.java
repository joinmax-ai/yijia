package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.dao.h5.CouponDao;
import com.yijia.shopping.dao.h5.MemberCouponDao;
import com.yijia.shopping.entity.h5.mysql.Coupon;
import com.yijia.shopping.entity.h5.mysql.MemberCoupon;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 优惠券服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponDao couponDao;
    private final MemberCouponDao memberCouponDao;

    /**
     * 获取可领取的优惠券列表
     */
    public List<Coupon> getAvailableCoupons() {
        LocalDateTime now = LocalDateTime.now();
        return couponDao.selectList(
                new LambdaQueryWrapper<Coupon>()
                        .eq(Coupon::getStatus, 1)
                        .le(Coupon::getStartTime, now)
                        .ge(Coupon::getEndTime, now)
                        .and(w -> w
                                .eq(Coupon::getTotalCount, 0)
                                .or()
                                .apply("receive_count < total_count"))
                        .orderByDesc(Coupon::getCreateTime));
    }

    /**
     * 领取优惠券
     * 
     * @return [错误信息, MemberCoupon对象]
     */
    @Transactional
    public Object[] receiveCoupon(Long memberId, Long couponId) {
        Coupon coupon = couponDao.selectById(couponId);
        if (coupon == null) {
            return new Object[] { "优惠券不存在", null };
        }

        LocalDateTime now = LocalDateTime.now();
        // 检查优惠券状态
        if (coupon.getStatus() != 1) {
            return new Object[] { "优惠券已停用", null };
        }
        if (now.isBefore(coupon.getStartTime())) {
            return new Object[] { "优惠券未开始", null };
        }
        if (now.isAfter(coupon.getEndTime())) {
            return new Object[] { "优惠券已过期", null };
        }

        // 检查库存
        if (coupon.getTotalCount() > 0 && coupon.getReceiveCount() >= coupon.getTotalCount()) {
            return new Object[] { "优惠券已领完", null };
        }

        // 检查个人限领
        Long userReceiveCount = memberCouponDao.selectCount(
                new LambdaQueryWrapper<MemberCoupon>()
                        .eq(MemberCoupon::getMemberId, memberId)
                        .eq(MemberCoupon::getCouponId, couponId));
        if (userReceiveCount >= coupon.getPerLimit()) {
            return new Object[] { "已达领取上限", null };
        }

        // 创建会员优惠券
        MemberCoupon memberCoupon = new MemberCoupon();
        memberCoupon.setMemberId(memberId);
        memberCoupon.setCouponId(couponId);
        memberCoupon.setStatus(0);
        memberCoupon.setCreateTime(now);
        memberCouponDao.insert(memberCoupon);

        // 更新领取数量
        coupon.setReceiveCount(coupon.getReceiveCount() + 1);
        couponDao.updateById(coupon);

        return new Object[] { null, memberCoupon };
    }

    /**
     * 获取我的优惠券
     */
    public Page<MemberCoupon> getMyCoupons(Long memberId, Integer status, Integer pageNo, Integer pageSize) {
        Page<MemberCoupon> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<MemberCoupon> wrapper = new LambdaQueryWrapper<MemberCoupon>()
                .eq(MemberCoupon::getMemberId, memberId)
                .orderByDesc(MemberCoupon::getCreateTime);

        if (status != null) {
            wrapper.eq(MemberCoupon::getStatus, status);
        }

        memberCouponDao.selectPage(page, wrapper);

        // 关联优惠券信息
        for (MemberCoupon mc : page.getRecords()) {
            Coupon coupon = couponDao.selectById(mc.getCouponId());
            mc.setCoupon(coupon);
        }

        return page;
    }

    /**
     * 获取可用于订单的优惠券
     */
    public List<MemberCoupon> getUsableCoupons(Long memberId, BigDecimal orderAmount) {
        LocalDateTime now = LocalDateTime.now();

        // 获取未使用的优惠券
        List<MemberCoupon> memberCoupons = memberCouponDao.selectList(
                new LambdaQueryWrapper<MemberCoupon>()
                        .eq(MemberCoupon::getMemberId, memberId)
                        .eq(MemberCoupon::getStatus, 0));

        // 过滤可使用的优惠券
        return memberCoupons.stream()
                .filter(mc -> {
                    Coupon coupon = couponDao.selectById(mc.getCouponId());
                    if (coupon == null)
                        return false;
                    mc.setCoupon(coupon);

                    // 检查时间
                    if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
                        return false;
                    }

                    // 检查金额门槛
                    return orderAmount.compareTo(coupon.getMinAmount()) >= 0;
                })
                .toList();
    }

    /**
     * 使用优惠券
     * 
     * @return 错误信息，null表示成功
     */
    @Transactional
    public String useCoupon(Long memberCouponId, String orderId) {
        MemberCoupon memberCoupon = memberCouponDao.selectById(memberCouponId);
        if (memberCoupon == null || memberCoupon.getStatus() != 0) {
            return "优惠券不可用";
        }

        memberCoupon.setStatus(1);
        memberCoupon.setOrderId(orderId);
        memberCoupon.setUseTime(LocalDateTime.now());
        memberCouponDao.updateById(memberCoupon);

        // 更新使用数量
        Coupon coupon = couponDao.selectById(memberCoupon.getCouponId());
        if (coupon != null) {
            coupon.setUseCount(coupon.getUseCount() + 1);
            couponDao.updateById(coupon);
        }
        return null;
    }

    /**
     * 计算优惠金额
     */
    public BigDecimal calculateDiscount(Long couponId, BigDecimal orderAmount) {
        Coupon coupon = couponDao.selectById(couponId);
        if (coupon == null)
            return BigDecimal.ZERO;

        // 检查金额门槛
        if (orderAmount.compareTo(coupon.getMinAmount()) < 0) {
            return BigDecimal.ZERO;
        }

        switch (coupon.getType()) {
            case 1: // 满减
            case 3: // 直减
                return coupon.getAmount();
            case 2: // 折扣
                BigDecimal discount = orderAmount.multiply(
                        BigDecimal.ONE.subtract(coupon.getAmount().divide(BigDecimal.valueOf(100))));
                return discount.max(BigDecimal.ZERO);
            default:
                return BigDecimal.ZERO;
        }
    }

    /**
     * 获取用户优惠券列表
     * 
     * @param memberId 会员ID
     * @param status   状态：null全部 0未使用 1已使用 2已过期
     * @param pageNo   页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    public java.util.Map<String, Object> getMemberCoupons(Long memberId, Integer status, Integer pageNo,
            Integer pageSize) {
        Page<MemberCoupon> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<MemberCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberCoupon::getMemberId, memberId);

        if (status != null) {
            wrapper.eq(MemberCoupon::getStatus, status);
        }

        wrapper.orderByDesc(MemberCoupon::getCreateTime);
        memberCouponDao.selectPage(page, wrapper);

        // 关联查询优惠券详情
        java.util.List<java.util.Map<String, Object>> list = new java.util.ArrayList<>();
        for (MemberCoupon mc : page.getRecords()) {
            java.util.Map<String, Object> item = new java.util.HashMap<>();
            item.put("id", mc.getId());
            item.put("status", mc.getStatus());
            item.put("useTime", mc.getUseTime());
            item.put("createTime", mc.getCreateTime());

            Coupon coupon = couponDao.selectById(mc.getCouponId());
            if (coupon != null) {
                item.put("name", coupon.getName());
                item.put("type", coupon.getType());
                item.put("amount", coupon.getAmount());
                item.put("minAmount", coupon.getMinAmount());
                item.put("endTime", coupon.getEndTime());
            }
            list.add(item);
        }

        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("total", page.getTotal());
        result.put("list", list);
        return result;
    }

    /**
     * 获取用户可用的优惠券列表（用于订单结算）
     * 
     * @param memberId 会员ID
     * @return 可用的Coupon列表
     */
    public List<Coupon> getMemberAvailableCoupons(Long memberId) {
        LocalDateTime now = LocalDateTime.now();

        // 查询用户未使用的优惠券
        List<MemberCoupon> memberCoupons = memberCouponDao.selectList(
                new LambdaQueryWrapper<MemberCoupon>()
                        .eq(MemberCoupon::getMemberId, memberId)
                        .eq(MemberCoupon::getStatus, 0)); // 未使用

        // 获取对应的优惠券详情并过滤有效期
        java.util.List<Coupon> result = new java.util.ArrayList<>();
        for (MemberCoupon mc : memberCoupons) {
            Coupon coupon = couponDao.selectById(mc.getCouponId());
            if (coupon != null && coupon.getStatus() == 1) {
                // 检查有效期
                if ((coupon.getStartTime() == null || coupon.getStartTime().isBefore(now)) &&
                        (coupon.getEndTime() == null || coupon.getEndTime().isAfter(now))) {
                    result.add(coupon);
                }
            }
        }
        return result;
    }
}
