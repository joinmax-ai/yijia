package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商品实体类 (Admin端)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_product")
public class SysProduct extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 商品编码（唯一) */
    private String sku;

    /** 商品名称 */
    private String name;

    /** 品牌ID */
    private String brandId;

    /** 品牌名称（非数据库字段，用于显示） */
    @TableField(exist = false)
    private String brandName;

    /** 型号 */
    private String model;

    /** 电子卖场品目代码 */
    private String categoryCode;

    /** 品目名称 */
    private String categoryName;

    /** 款售价（含税） */
    private BigDecimal price;

    /** 市场价 */
    private BigDecimal marketPrice;

    /** 税率 */
    private BigDecimal taxRate;

    /** 库存数量 */
    private Integer stock;

    /** 销量（非数据库字段，从SKU表聚合） */
    @TableField(exist = false)
    private Integer sales;

    /** 计量单位 */
    private String unit;

    /** 重量(kg) */
    private BigDecimal weight;

    /** 状态：1上架 0下架 */
    private Integer status;

    /** 主图URL */
    private String mainImage;

    /** 商品简介/描述 */
    private String description;
}
