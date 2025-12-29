package com.yijia.shopping.entity.h5.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 秒杀订单实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_seckill_order")
public class SeckillOrder extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号 */
    private String orderId;

    /** 会员ID */
    private Long memberId;

    /** 活动ID */
    private Long activityId;

    /** 秒杀商品ID */
    private Long seckillProductId;

    /** 商品ID */
    private Long productId;

    /** SKU ID */
    private Long skuId;

    /** 商品名称 */
    private String productName;

    /** 商品图片 */
    private String productImage;

    /** 秒杀价 */
    private BigDecimal seckillPrice;

    /** 购买数量 */
    private Integer quantity;

    /** 支付金额 */
    private BigDecimal payAmount;

    /** 状态 0待支付 1已支付 2已取消 */
    private Integer status;

    /** 支付时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;
}
