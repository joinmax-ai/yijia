package com.yijia.shopping.entity.admin.dto;

import lombok.Data;

/**
 * 后台订单相关DTO
 */
public class AdminOrderDTO {

    /**
     * 订单查询请求
     */
    @Data
    public static class QueryRequest {
        /** 订单号 */
        private String orderId;
        /** 卖场订单号 */
        private String mallOrderId;
        /** 订单状态 */
        private Integer status;
        /** 收货人姓名 */
        private String consigneeName;
        /** 收货人电话 */
        private String consigneePhone;
        /** 开始日期 */
        private String startDate;
        /** 结束日期 */
        private String endDate;
        /** 页码 */
        private Integer pageNo = 1;
        /** 每页数量 */
        private Integer pageSize = 10;
    }

    /**
     * 发货请求
     */
    @Data
    public static class ShipRequest {
        /** 物流公司 */
        private String logisticsCompany;
        /** 物流单号 */
        private String logisticsNo;
    }

    /**
     * 订单备注请求
     */
    @Data
    public static class RemarkRequest {
        /** 备注 */
        private String remark;
    }
}
