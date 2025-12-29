package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 秒杀商品实体类 (Admin端)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_seckill_product")
public class SysSeckillProduct extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 活动ID */
    private Long activityId;

    /** 商品ID */
    private Long productId;

    /** SKU ID */
    private Long skuId;

    /** 商品名称 */
    private String productName;

    /** 商品图片 */
    private String productImage;

    /** 原价 */
    private BigDecimal originalPrice;

    /** 秒杀价 */
    private BigDecimal seckillPrice;

    /** 秒杀库存 */
    private Integer stock;

    /** 已售数量 */
    private Integer soldCount;

    /** 限购数量(0不限) */
    private Integer limitCount;

    /** 排序 */
    private Integer sort;

    /** 状态,0禁用 1启用 */
    private Integer status;
}
