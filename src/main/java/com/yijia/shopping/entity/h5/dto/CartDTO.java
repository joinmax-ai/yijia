package com.yijia.shopping.entity.h5.dto;

import lombok.Data;
import java.util.List;

/**
 * 购物车相关DTO
 */
public class CartDTO {

    /**
     * 添加购物车请求
     */
    @Data
    public static class AddRequest {
        /** 商品SKU */
        private String sku;
        /** 数量 */
        private Integer quantity = 1;
    }

    /**
     * 更新购物车数量请求
     */
    @Data
    public static class UpdateRequest {
        /** 购物车项ID */
        private Long id;
        /** 数量 */
        private Integer quantity;
    }

    /**
     * 删除购物车请求
     */
    @Data
    public static class RemoveRequest {
        /** 购物车项ID列表 */
        private List<Long> ids;
    }

    /**
     * 选中/取消选中请求
     */
    @Data
    public static class CheckRequest {
        /** 购物车项ID */
        private Long id;
        /** 是否选中 */
        private Boolean checked;
    }

    /**
     * 全选/取消全选请求
     */
    @Data
    public static class CheckAllRequest {
        /** 是否选中 */
        private Boolean checked;
    }
}
