package com.yijia.shopping.entity.h5.dto;

import lombok.Data;
import java.util.List;

/**
 * 退货相关DTO
 */
public class ReturnDTO {

    /**
     * 退货申请请求
     */
    @Data
    public static class ApplyRequest {
        /** 订单ID */
        private String orderId;
        /** 订单项ID */
        private Long orderItemId;
        /** 退货原因 */
        private String reason;
        /** 问题描述 */
        private String description;
        /** 图片列表 */
        private List<String> images;
    }

    /**
     * 退货物流信息请求
     */
    @Data
    public static class LogisticsRequest {
        /** 物流公司 */
        private String logisticsCompany;
        /** 物流单号 */
        private String logisticsNo;
    }
}
