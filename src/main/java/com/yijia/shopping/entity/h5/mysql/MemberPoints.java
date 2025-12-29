package com.yijia.shopping.entity.h5.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 会员积分记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_member_points")
public class MemberPoints extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 会员ID */
    private Long memberId;

    /** 类型 1获取 2消费 3过期 */
    private Integer type;

    /** 积分数量 */
    private Integer points;

    /** 积分余额 */
    private Integer balance;

    /** 来源 order订单 sign签到 activity活动 */
    private String source;

    /** 关联订单号 */
    private String orderId;

    /** 备注 */
    private String remark;
}
