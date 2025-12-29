package com.yijia.shopping.entity.app.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * App端购物车实体（映射cart_item表）
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cart_item")
public class AppCartItem extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 会员ID */
    private Long memberId;

    /** 商品ID */
    private Long productId;

    /** SKU ID */
    private Long skuId;

    /** 商品数量 */
    private Integer quantity;

    /** 商品价格（加入购物车时的价格）*/
    private BigDecimal price;

    /** 是否选中：0未选中 1选中 */
    private Integer selected;

    /** 设备标识（App特有）*/
    private String deviceId;
}
