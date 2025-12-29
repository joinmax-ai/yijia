package com.yijia.shopping.service.h5;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.yijia.shopping.dao.h5.PromotionDao;
import com.yijia.shopping.entity.h5.mysql.Promotion;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 促销服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionService {

    private final PromotionDao promotionDao;

    /**
     * 获取当前有效促销活动
     */
    public List<Promotion> getActivePromotions() {
        return promotionDao.findActivePromotions();
    }

    /**
     * 计算订单促销优惠
     * 
     * @param orderAmount 订单金额
     * @param categoryIds 订单中商品的分类ID列表
     * @param productIds  订单中商品的商品ID列表
     * @return 促销结果
     */
    public PromotionResult calculatePromotion(BigDecimal orderAmount, List<String> categoryIds, List<Long> productIds) {
        List<Promotion> activePromotions = getActivePromotions();

        PromotionResult result = new PromotionResult();
        result.setOriginalAmount(orderAmount);
        result.setDiscountAmount(BigDecimal.ZERO);
        result.setAppliedPromotions(new ArrayList<>());

        Set<String> categorySet = categoryIds != null ? categoryIds.stream().collect(Collectors.toSet()) : Set.of();
        Set<Long> productSet = productIds != null ? productIds.stream().collect(Collectors.toSet()) : Set.of();

        for (Promotion promotion : activePromotions) {
            // 检查适用范围
            if (!isApplicable(promotion, categorySet, productSet)) {
                continue;
            }

            // 计算优惠
            BigDecimal discount = calculateDiscount(promotion, orderAmount);
            if (discount.compareTo(BigDecimal.ZERO) > 0) {
                result.setDiscountAmount(result.getDiscountAmount().add(discount));
                result.getAppliedPromotions().add(new AppliedPromotion(
                        promotion.getId(),
                        promotion.getName(),
                        promotion.getType(),
                        discount));
            }
        }

        result.setFinalAmount(orderAmount.subtract(result.getDiscountAmount()));
        if (result.getFinalAmount().compareTo(BigDecimal.ZERO) < 0) {
            result.setFinalAmount(BigDecimal.ZERO);
        }

        return result;
    }

    /**
     * 检查促销是否适用
     */
    private boolean isApplicable(Promotion promotion, Set<String> categoryIds, Set<Long> productIds) {
        String scope = promotion.getScope();
        if ("all".equals(scope)) {
            return true;
        }

        String scopeValue = promotion.getScopeValue();
        if (scopeValue == null || scopeValue.isEmpty()) {
            return false;
        }

        List<String> values = Arrays.asList(scopeValue.split(","));

        if ("category".equals(scope)) {
            return values.stream().anyMatch(categoryIds::contains);
        } else if ("product".equals(scope)) {
            return values.stream().anyMatch(v -> productIds.contains(Long.parseLong(v)));
        }

        return false;
    }

    /**
     * 计算优惠金额
     */
    private BigDecimal calculateDiscount(Promotion promotion, BigDecimal orderAmount) {
        String type = promotion.getType();
        String rules = promotion.getRules();

        if (rules == null || rules.isEmpty()) {
            return BigDecimal.ZERO;
        }

        try {
            if ("full_reduce".equals(type)) {
                // 满减规则: [{"threshold": 100, "reduce": 10}, {"threshold": 200, "reduce": 30}]
                JSONArray ruleArray = JSON.parseArray(rules);
                BigDecimal maxReduce = BigDecimal.ZERO;

                for (int i = 0; i < ruleArray.size(); i++) {
                    JSONObject rule = ruleArray.getJSONObject(i);
                    BigDecimal threshold = rule.getBigDecimal("threshold");
                    BigDecimal reduce = rule.getBigDecimal("reduce");

                    if (orderAmount.compareTo(threshold) >= 0 && reduce.compareTo(maxReduce) > 0) {
                        maxReduce = reduce;
                    }
                }
                return maxReduce;

            } else if ("discount".equals(type)) {
                // 折扣规则: {"discount": 0.9, "maxReduce": 50}
                JSONObject rule = JSON.parseObject(rules);
                BigDecimal discount = rule.getBigDecimal("discount");
                BigDecimal maxReduce = rule.getBigDecimal("maxReduce");

                BigDecimal discountAmount = orderAmount.multiply(BigDecimal.ONE.subtract(discount));
                if (maxReduce != null && discountAmount.compareTo(maxReduce) > 0) {
                    discountAmount = maxReduce;
                }
                return discountAmount;
            }
        } catch (Exception e) {
            log.error("解析促销规则失败: {}", rules, e);
        }

        return BigDecimal.ZERO;
    }

    @Data
    public static class PromotionResult {
        private BigDecimal originalAmount;
        private BigDecimal discountAmount;
        private BigDecimal finalAmount;
        private List<AppliedPromotion> appliedPromotions;
    }

    @Data
    public static class AppliedPromotion {
        private Long promotionId;
        private String promotionName;
        private String type;
        private BigDecimal discountAmount;

        public AppliedPromotion(Long promotionId, String promotionName, String type, BigDecimal discountAmount) {
            this.promotionId = promotionId;
            this.promotionName = promotionName;
            this.type = type;
            this.discountAmount = discountAmount;
        }
    }
}

