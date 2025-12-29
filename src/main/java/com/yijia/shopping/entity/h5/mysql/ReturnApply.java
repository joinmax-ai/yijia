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
 * 款货申请实现
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_return_apply")
public class ReturnApply extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单ID */
    private String orderId;

    /** 订单项ID */
    private Long orderItemId;

    /** 会员ID */
    private Long memberId;

    /** 商品SKU */
    private String sku;

    /** 商品名称 */
    private String productName;

    /** 款货数*/
    private Integer quantity;

    /** 款货原*/
    private String reason;

    /** 问题描述 */
    private String description;

    /** 图片JSON */
    private String images;

    /** 状态：0待审1审核通过 2审核拒绝 3款货完*/
    private Integer status;

    /** 款款金*/
    private BigDecimal refundAmount;

    /** 物流公司 */
    private String logisticsCompany;

    /** 物流单号 */
    private String logisticsNo;

    /** 处理时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime handleTime;

    /** 处理备注 */
    private String handleNote;
}
