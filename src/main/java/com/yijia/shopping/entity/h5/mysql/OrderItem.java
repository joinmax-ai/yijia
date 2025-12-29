package com.yijia.shopping.entity.h5.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 订单明细实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_order_item")
public class OrderItem extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 电商订单号 */
    private String orderId;

    /** 商品SKU编码 */
    private String sku;

    /** 商品名称 */
    private String name;

    /** 购买数量 */
    private Integer quantity;

    /** 商品单价 */
    private BigDecimal price;

    /** 小计金额 */
    private BigDecimal amount;

    /** 税率 */
    private BigDecimal taxRate;
}
