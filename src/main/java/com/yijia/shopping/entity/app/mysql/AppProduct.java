package com.yijia.shopping.entity.app.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * App端商品实体（映射product表）
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product")
public class AppProduct extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 商品名称 */
    private String name;

    /** 商品副标题 */
    private String subtitle;

    /** 商品分类ID */
    private Long categoryId;

    /** 品牌ID */
    private Long brandId;

    /** 商品图片URL列表（逗号分隔）*/
    private String images;

    /** 商品价格 */
    private BigDecimal price;

    /** 原价 */
    private BigDecimal originalPrice;

    /** 库存 */
    private Integer stock;

    /** 销量 */
    private Integer sales;

    /** 商品详情 */
    @TableField(exist = false)
    private String detail;

    /** 商品状态：0下架 1上架 */
    private Integer status;

    /** 排序权重 */
    private Integer sort;
}
