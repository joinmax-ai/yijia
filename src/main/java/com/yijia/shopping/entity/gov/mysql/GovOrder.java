package com.yijia.shopping.entity.gov.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 政府端订单实体（映射order表）
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("`order`")
public class GovOrder extends BaseEntity {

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

    /** 支付方式：1微信 2支付宝 3余额 4政府采购 */
    private Integer payType;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 政府采购订单号（Gov特有）*/
    private String govPurchaseNo;

    /** 政府审核状态：0待审核 1审核通过 2审核拒绝（Gov特有）*/
    private Integer govAuditStatus;

    /** 政府审核人ID（Gov特有）*/
    private Long govAuditorId;

    /** 政府审核时间（Gov特有）*/
    private LocalDateTime govAuditTime;

    /** 政府审核意见（Gov特有）*/
    private String govAuditComment;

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
