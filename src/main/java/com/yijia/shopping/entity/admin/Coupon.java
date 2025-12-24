package com.yijia.shopping.entity.admin;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券实现
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_coupon")
public class Coupon extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 优惠券名*/
    private String name;

    /** 类型 1满减 2折扣 3直减 */
    private Integer type;

    /** 优惠金额/折扣*/
    private BigDecimal amount;

    /** 款低消费金*/
    private BigDecimal minAmount;

    /** 款始时*/
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /** 发放总量无限*/
    private Integer totalCount;

    /** 已领取数*/
    private Integer receiveCount;

    /** 已使用数*/
    private Integer useCount;

    /** 每人限领数量 */
    private Integer perLimit;

    /** 状态,1启用用 0禁用 2已过*/
    private Integer status;
}
