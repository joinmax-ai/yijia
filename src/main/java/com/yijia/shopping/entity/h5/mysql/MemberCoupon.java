package com.yijia.shopping.entity.h5.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yijia.shopping.common.entity.BaseEntity;
import com.yijia.shopping.entity.h5.mysql.Coupon;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 会员优惠券实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_member_coupon")
public class MemberCoupon extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 会员ID */
    private Long memberId;

    /** 优惠券ID */
    private Long couponId;

    /** 状态 0未使用 1已使用 2已过期 */
    private Integer status;

    /** 使用订单号 */
    private String orderId;

    /** 使用时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime useTime;

    /** 关联的优惠券信息（非数据库字段） */
    @TableField(exist = false)
    private Coupon coupon;
}
