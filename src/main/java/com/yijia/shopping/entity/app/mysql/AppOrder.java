package com.yijia.shopping.entity.app.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * App端订单实体（映射order表）
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("`order`")
public class AppOrder extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 会员ID */
    private Long memberId;

    /** 订单总金额 */
    private BigDecimal totalAmount;

    /** 优惠金额 */
    private BigDecimal discountAmount;

    /** 实付金额 */
    private BigDecimal payAmount;

    /** 支付方式：1微信 2支付宝 3余额 */
    private Integer payType;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** App订单来源：1 Android 2 iOS（App特有）*/
    private Integer appSource;

    /** 订单状态：0待支付 1已支付 2已发货 3已完成 4已取消 5已退款 */
    private Integer status;

    /** 收货地址ID */
    private Long addressId;

    /** 收货人姓名 */
    private String consignee;

    /** 收货人手机号 */
    private String consigneePhone;

    /** 收货地址 */
    private String consigneeAddress;

    /** 物流公司 */
    private String logistics;

    /** 物流单号 */
    private String logisticsNo;

    /** 订单备注 */
    private String remark;

    /** 取消原因 */
    private String cancelReason;

    /** 取消时间 */
    private LocalDateTime cancelTime;

    /** 完成时间 */
    private LocalDateTime finishTime;
}
