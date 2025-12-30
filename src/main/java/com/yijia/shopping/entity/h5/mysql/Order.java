package com.yijia.shopping.entity.h5.mysql;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_order")
public class Order extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 电商订单号 */
    private String orderId;

    /** 商城订单号 */
    private String mallOrderId;

    /** 会员ID */
    private Long memberId;

    /** 订单状态：0待支付 1已支付 2已接单 3已发货 4已完成 5已取消 6退款中 7已退款 */
    private Integer status;

    /** 下单时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderTime;

    /** 订单总金额 */
    private BigDecimal totalAmount;

    /** 实付金额 */
    private BigDecimal payAmount;

    /** 运费 */
    private BigDecimal freight;

    /** 采购单位名称 */
    private String buyerName;

    /** 采购单位统一社会信用代码 */
    private String buyerCode;

    /** 收货人姓名 */
    private String consigneeName;

    /** 收货人电话 */
    private String consigneePhone;

    /** 省代码 */
    private String provinceCode;

    /** 市代码 */
    private String cityCode;

    /** 区县代码 */
    private String districtCode;

    /** 详细地址 */
    private String address;

    /** 完整地址 (transient, computed from codes) */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String fullAddress;

    /** 邮编 */
    private String zipCode;

    /** 发票类型 1专票 2普票 3电子普票 */
    private Integer invoiceType;

    /** 发票抬头 */
    private String invoiceTitle;

    /** 税号 */
    private String invoiceTaxNo;

    /** 开户银行 */
    private String invoiceBankName;

    /** 银行账号 */
    private String invoiceBankAccount;

    /** 发票地址 */
    private String invoiceAddress;

    /** 发票电话 */
    private String invoicePhone;

    /** 发票邮箱 */
    private String invoiceEmail;

    /** 物流公司 */
    private String logisticsCompany;

    /** 物流公司代码 */
    private String logisticsCompanyCode;

    /** 物流单号 */
    private String logisticsTrackingNo;

    /** 发货时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime shipTime;

    /** 签收时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime receiveTime;

    /** 备注 */
    private String remark;

    /** 要求送达日期 */
    private String requiredDeliveryDate;

    /** 支付方式：wechat微信 alipay支付宝 */
    private String payMethod;

    /** 交易流水号 */
    private String transactionId;

    /** 支付时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;

    /** 退款时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime refundTime;
}
