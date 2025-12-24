package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.enums.ErrorCode;
import com.yijia.shopping.common.exception.BusinessException;
import com.yijia.shopping.dao.h5.CouponDao;
import com.yijia.shopping.dao.h5.MemberCouponDao;
import com.yijia.shopping.entity.admin.Coupon;
import com.yijia.shopping.entity.h5.MemberCoupon;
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
     * 领取优惠
     */
    @Transactional
    public MemberCoupon receiveCoupon(Long memberId, Long couponId) {
        Coupon coupon = couponDao.selectById(couponId);
        if (coupon == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "优惠券不存在");
        }

        LocalDateTime now = LocalDateTime.now();
        // 检查优惠券状态,
        if (coupon.getStatus() != 1) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "优惠券已停用");
        }
        if (now.isBefore(coupon.getStartTime())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "优惠券未开始");
        }
        if (now.isAfter(coupon.getEndTime())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "优惠券已过期");
        }

        // 检查库存
        if (coupon.getTotalCount() > 0 && coupon.getReceiveCount() >= coupon.getTotalCount()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "优惠券已领完");
        }

        // 检查个人限制
        Long userReceiveCount = memberCouponDao.selectCount(
                new LambdaQueryWrapper<MemberCoupon>()
                        .eq(MemberCoupon::getMemberId, memberId)
                        .eq(MemberCoupon::getCouponId, couponId));
        if (userReceiveCount >= coupon.getPerLimit()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "已达领取上限");
        }

        // 创建会员优惠
        MemberCoupon memberCoupon = new MemberCoupon();
        memberCoupon.setMemberId(memberId);
        memberCoupon.setCouponId(couponId);
        memberCoupon.setStatus(0);
        memberCoupon.setCreateTime(now);
        memberCouponDao.insert(memberCoupon);

        // 更新领取数量
        coupon.setReceiveCount(coupon.getReceiveCount() + 1);
        couponDao.updateById(coupon);

        return memberCoupon;
    }

    /**
     * 获取我的优惠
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
     * 获取可用于订单的优惠
     */
    public List<MemberCoupon> getUsableCoupons(Long memberId, BigDecimal orderAmount) {
        LocalDateTime now = LocalDateTime.now();

        // 获取未使用的优惠
        List<MemberCoupon> memberCoupons = memberCouponDao.selectList(
                new LambdaQueryWrapper<MemberCoupon>()
                        .eq(MemberCoupon::getMemberId, memberId)
                        .eq(MemberCoupon::getStatus, 0));

        // 过滤可使用的优惠
        return memberCoupons.stream()
                .filter(mc -> {
                    Coupon coupon = couponDao.selectById(mc.getCouponId());
                    if (coupon == null)
                        return false;
                    mc.setCoupon(coupon);

                    // 检查时
                    if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
                        return false;
                    }

                    // 检查金额门槛
                    return orderAmount.compareTo(coupon.getMinAmount()) >= 0;
                })
                .toList();
    }

    /**
     * 使用优惠
     */
    @Transactional
    public void useCoupon(Long memberCouponId, String orderId) {
        MemberCoupon memberCoupon = memberCouponDao.selectById(memberCouponId);
        if (memberCoupon == null || memberCoupon.getStatus() != 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "优惠券不可用");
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
}
