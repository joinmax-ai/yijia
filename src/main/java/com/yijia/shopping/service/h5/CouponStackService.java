package com.yijia.shopping.service.h5;

import com.yijia.shopping.entity.h5.mysql.Coupon;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 优惠券叠加规则服务
 * 支持多种优惠券类型的叠加计算
 * 
 * 叠加规则：
 * 1. 满减券 + 满减券 = 不可叠加（同类型互斥）
 * 2. 满减券 + 折扣券 = 可叠加（先折扣后满减）
 * 3. 满减券 + 品类券 = 可叠加（品类券先用于特定品类）
 * 4. 平台券 + 店铺券 = 可叠加（各自作用范围不同）
 * 
 * @author YiJia
 * @date 2025-12-25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CouponStackService {

    /**
     * 优惠券类型
     */
    public static final int TYPE_AMOUNT = 1; // 满减券（固定金额）
    public static final int TYPE_DISCOUNT = 2; // 折扣券（百分比）
    public static final int TYPE_CATEGORY = 3; // 品类券
    public static final int TYPE_SHIPPING = 4; // 运费券

    /**
     * 叠加规则配置
     * true = 可叠加, false = 不可叠加
     */
    private static final Map<String, Boolean> STACK_RULES = new HashMap<>();

    static {
        // 同类型互斥
        STACK_RULES.put("1-1", false); // 满减+满减 不可叠加
        STACK_RULES.put("2-2", false); // 折扣+折扣 不可叠加
        STACK_RULES.put("3-3", false); // 品类+品类 不可叠加
        STACK_RULES.put("4-4", false); // 运费+运费 不可叠加

        // 不同类型可叠加
        STACK_RULES.put("1-2", true); // 满减+折扣 可叠加
        STACK_RULES.put("1-3", true); // 满减+品类 可叠加
        STACK_RULES.put("1-4", true); // 满减+运费 可叠加
        STACK_RULES.put("2-3", true); // 折扣+品类 可叠加
        STACK_RULES.put("2-4", true); // 折扣+运费 可叠加
        STACK_RULES.put("3-4", true); // 品类+运费 可叠加
    }

    /**
     * 检查两张优惠券是否可叠加
     *
     * @param coupon1 优惠券1
     * @param coupon2 优惠券2
     * @return 是否可叠加
     */
    public boolean canStack(Coupon coupon1, Coupon coupon2) {
        if (coupon1 == null || coupon2 == null) {
            return false;
        }

        int type1 = coupon1.getType();
        int type2 = coupon2.getType();

        // 确保key格式一致（小的在前）
        String key = type1 <= type2 ? type1 + "-" + type2 : type2 + "-" + type1;
        return STACK_RULES.getOrDefault(key, false);
    }

    /**
     * 筛选可叠加使用的优惠券组合
     * 返回最优组合（优惠金额最大）
     *
     * @param coupons     可用优惠券列表
     * @param orderAmount 订单金额
     * @return 最优优惠券组合
     */
    public List<Coupon> getBestCouponCombination(List<Coupon> coupons, BigDecimal orderAmount) {
        if (coupons == null || coupons.isEmpty()) {
            return Collections.emptyList();
        }

        // 过滤满足门槛的优惠券
        List<Coupon> validCoupons = coupons.stream()
                .filter(c -> c.getMinAmount() == null ||
                        orderAmount.compareTo(c.getMinAmount()) >= 0)
                .collect(Collectors.toList());

        if (validCoupons.isEmpty()) {
            return Collections.emptyList();
        }

        // 按类型分组
        Map<Integer, List<Coupon>> byType = validCoupons.stream()
                .collect(Collectors.groupingBy(Coupon::getType));

        // 每种类型选最优的一张
        List<Coupon> bestOfEachType = new ArrayList<>();
        for (List<Coupon> typeCoupons : byType.values()) {
            // 按优惠金额排序，取最大的
            Coupon best = typeCoupons.stream()
                    .max(Comparator.comparing(c -> calculateDiscount(c, orderAmount)))
                    .orElse(null);
            if (best != null) {
                bestOfEachType.add(best);
            }
        }

        // 生成所有可能的叠加组合
        List<List<Coupon>> allCombinations = generateStackableCombinations(bestOfEachType);

        // 计算每个组合的总优惠，选最优
        return allCombinations.stream()
                .max(Comparator.comparing(combo -> calculateTotalDiscount(combo, orderAmount)))
                .orElse(Collections.emptyList());
    }

    /**
     * 计算单张优惠券的优惠金额
     *
     * @param coupon      优惠券
     * @param orderAmount 订单金额
     * @return 优惠金额
     */
    public BigDecimal calculateDiscount(Coupon coupon, BigDecimal orderAmount) {
        if (coupon == null) {
            return BigDecimal.ZERO;
        }

        // 检查门槛
        if (coupon.getMinAmount() != null &&
                orderAmount.compareTo(coupon.getMinAmount()) < 0) {
            return BigDecimal.ZERO;
        }

        switch (coupon.getType()) {
            case TYPE_AMOUNT: // 满减券
            case TYPE_CATEGORY: // 品类券（按满减处理）
            case TYPE_SHIPPING: // 运费券（按满减处理）
                return coupon.getAmount() != null ? coupon.getAmount() : BigDecimal.ZERO;

            case TYPE_DISCOUNT: // 折扣券
                if (coupon.getAmount() != null) {
                    // amount存储折扣值，如8.5表示85折
                    BigDecimal discountRate = BigDecimal.ONE.subtract(
                            coupon.getAmount().divide(BigDecimal.TEN, 4, RoundingMode.HALF_UP));
                    return orderAmount.multiply(discountRate).setScale(2, RoundingMode.HALF_UP);
                }
                return BigDecimal.ZERO;

            default:
                return BigDecimal.ZERO;
        }
    }

    /**
     * 计算优惠券组合的总优惠金额
     * 按优先级顺序计算：折扣券 > 品类券 > 满减券 > 运费券
     *
     * @param coupons     优惠券组合
     * @param orderAmount 订单金额
     * @return 总优惠金额
     */
    public BigDecimal calculateTotalDiscount(List<Coupon> coupons, BigDecimal orderAmount) {
        if (coupons == null || coupons.isEmpty()) {
            return BigDecimal.ZERO;
        }

        // 按类型优先级排序
        List<Coupon> sorted = coupons.stream()
                .sorted(Comparator.comparingInt(c -> {
                    switch (c.getType()) {
                        case TYPE_DISCOUNT:
                            return 1;
                        case TYPE_CATEGORY:
                            return 2;
                        case TYPE_AMOUNT:
                            return 3;
                        case TYPE_SHIPPING:
                            return 4;
                        default:
                            return 5;
                    }
                }))
                .collect(Collectors.toList());

        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal currentAmount = orderAmount;

        for (Coupon coupon : sorted) {
            BigDecimal discount = calculateDiscount(coupon, currentAmount);
            totalDiscount = totalDiscount.add(discount);

            // 折扣后金额用于下一张券计算门槛
            currentAmount = currentAmount.subtract(discount);
            if (currentAmount.compareTo(BigDecimal.ZERO) <= 0) {
                currentAmount = BigDecimal.ZERO;
            }
        }

        return totalDiscount;
    }

    /**
     * 计算使用优惠券后的实付金额
     *
     * @param coupons     优惠券组合
     * @param orderAmount 订单金额
     * @return 实付金额
     */
    public BigDecimal calculatePayAmount(List<Coupon> coupons, BigDecimal orderAmount) {
        BigDecimal discount = calculateTotalDiscount(coupons, orderAmount);
        BigDecimal payAmount = orderAmount.subtract(discount);
        return payAmount.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : payAmount;
    }

    /**
     * 生成所有可叠加的优惠券组合
     */
    private List<List<Coupon>> generateStackableCombinations(List<Coupon> coupons) {
        List<List<Coupon>> result = new ArrayList<>();

        if (coupons.isEmpty()) {
            return result;
        }

        // 单张使用
        for (Coupon c : coupons) {
            result.add(Collections.singletonList(c));
        }

        // 两两组合
        for (int i = 0; i < coupons.size(); i++) {
            for (int j = i + 1; j < coupons.size(); j++) {
                if (canStack(coupons.get(i), coupons.get(j))) {
                    result.add(Arrays.asList(coupons.get(i), coupons.get(j)));
                }
            }
        }

        // 三张及以上组合（递归检查所有两两是否可叠加）
        if (coupons.size() >= 3) {
            for (int i = 0; i < coupons.size(); i++) {
                for (int j = i + 1; j < coupons.size(); j++) {
                    for (int k = j + 1; k < coupons.size(); k++) {
                        Coupon c1 = coupons.get(i);
                        Coupon c2 = coupons.get(j);
                        Coupon c3 = coupons.get(k);
                        if (canStack(c1, c2) && canStack(c2, c3) && canStack(c1, c3)) {
                            result.add(Arrays.asList(c1, c2, c3));
                        }
                    }
                }
            }
        }

        return result;
    }

    /**
     * 优惠券使用结果
     */
    @Data
    public static class CouponResult {
        /** 使用的优惠券列表 */
        private List<Coupon> usedCoupons;
        /** 订单原金额 */
        private BigDecimal orderAmount;
        /** 优惠金额 */
        private BigDecimal discountAmount;
        /** 实付金额 */
        private BigDecimal payAmount;
        /** 优惠明细 */
        private List<String> discountDetails;
    }

    /**
     * 应用优惠券并返回详细结果
     *
     * @param coupons     要使用的优惠券
     * @param orderAmount 订单金额
     * @return 优惠券使用结果
     */
    public CouponResult applyCoupons(List<Coupon> coupons, BigDecimal orderAmount) {
        CouponResult result = new CouponResult();
        result.setOrderAmount(orderAmount);
        result.setUsedCoupons(coupons != null ? coupons : Collections.emptyList());

        if (coupons == null || coupons.isEmpty()) {
            result.setDiscountAmount(BigDecimal.ZERO);
            result.setPayAmount(orderAmount);
            result.setDiscountDetails(Collections.emptyList());
            return result;
        }

        List<String> details = new ArrayList<>();
        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal currentAmount = orderAmount;

        for (Coupon coupon : coupons) {
            BigDecimal discount = calculateDiscount(coupon, currentAmount);
            if (discount.compareTo(BigDecimal.ZERO) > 0) {
                totalDiscount = totalDiscount.add(discount);
                currentAmount = currentAmount.subtract(discount);
                details.add(String.format("%s: -¥%.2f", coupon.getName(), discount));
            }
        }

        result.setDiscountAmount(totalDiscount);
        result.setPayAmount(currentAmount.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : currentAmount);
        result.setDiscountDetails(details);

        log.info("优惠券应用: 原价={}, 优惠={}, 实付={}",
                orderAmount, totalDiscount, result.getPayAmount());

        return result;
    }
}

