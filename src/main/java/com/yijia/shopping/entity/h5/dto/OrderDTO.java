package com.yijia.shopping.entity.h5.dto;

import lombok.Data;
import java.util.List;

/**
 * 订单相关DTO
 */
public class OrderDTO {

    /**
     * 确认订单请求
     */
    @Data
    public static class ConfirmRequest {
        /** 购物车项ID列表 */
        private List<Long> cartIds;
    }

    /**
     * 提交订单请求
     */
    @Data
    public static class SubmitRequest {
        /** 收货地址ID */
        private Long addressId;
        /** 购物车项ID列表 */
        private List<Long> cartIds;
        /** 优惠券ID */
        private Long couponId;
        /** 备注 */
        private String remark;
        /** 发票类型 1专票 2普票 3电子普票 */
        private Integer invoiceType;
        /** 发票抬头 */
        private String invoiceTitle;
        /** 税号 */
        private String invoiceTaxNo;
    }

    /**
     * 取消订单请求
     */
    @Data
    public static class CancelRequest {
        /** 取消原因 */
        private String reason;
    }

    /**
     * 立即购买请求
     */
    @Data
    public static class BuyNowRequest {
        /** 商品SKU */
        private String sku;
        /** 购买数量 */
        private Integer quantity;
        /** 商品ID (可选) */
        private Long productId;
        /** 收货地址ID (提交时使用) */
        private Long addressId;
        /** 备注 */
        private String remark;
        /** 发票类型 */
        private Integer invoiceType;
        /** 发票抬头 */
        private String invoiceTitle;
        /** 税号 */
        private String invoiceTaxNo;
    }
}
