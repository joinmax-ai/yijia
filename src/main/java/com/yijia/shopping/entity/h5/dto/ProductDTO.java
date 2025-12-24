package com.yijia.shopping.entity.h5.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 商品相关DTO
 */
public class ProductDTO {

    /**
     * 商品保存请求（新增/修改）
     */
    @Data
    public static class SaveRequest {
        /** 商品ID（修改时传入） */
        private Long id;
        /** SKU编码 */
        private String sku;
        /** 商品名称 */
        private String name;
        /** 品牌 */
        private String brand;
        /** 品牌ID */
        private String brandId;
        /** 型号 */
        private String model;
        /** 品目代码 */
        private String categoryCode;
        /** 品目名称 */
        private String categoryName;
        /** 销售价 */
        private BigDecimal price;
        /** 市场价 */
        private BigDecimal marketPrice;
        /** 税率 */
        private BigDecimal taxRate;
        /** 库存 */
        private Integer stock;
        /** 计量单位 */
        private String unit;
        /** 重量 */
        private BigDecimal weight;
        /** 状态 1上架 0下架 */
        private Integer status;
        /** 主图URL */
        private String mainImage;
        /** 图片列表 */
        private List<String> images;
        /** 商品描述 */
        private String description;
        /** 技术参数JSON */
        private String parameters;
        /** 可配送地区代码 */
        private List<String> deliveryRegions;
    }

    /**
     * 商品查询请求
     */
    @Data
    public static class QueryRequest {
        /** 关键词 */
        private String keyword;
        /** 品目代码 */
        private String categoryCode;
        /** 状态 */
        private Integer status;
        /** 页码 */
        private Integer pageNo = 1;
        /** 每页数量 */
        private Integer pageSize = 10;
    }

    /**
     * 商品状态更新请求
     */
    @Data
    public static class StatusRequest {
        /** 状态 1上架 0下架 */
        private Integer status;
    }

    /**
     * 批量库存更新请求
     */
    @Data
    public static class StockUpdateRequest {
        /** SKU */
        private String sku;
        /** 库存数量 */
        private Integer stock;
    }
}
