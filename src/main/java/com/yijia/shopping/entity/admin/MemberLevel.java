package com.yijia.shopping.entity.admin;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 会员等级实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_member_level")
public class MemberLevel extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 等级代码 */
    private String code;

    /** 等级名称 */
    private String name;

    /** 等级图标 */
    private String icon;

    /** 款款成长*/
    private Integer growthValue;

    /** 折扣款.95表示95 */
    private BigDecimal discountRate;

    /** 包邮门槛(0表示无门槛包 */
    private BigDecimal freeShippingThreshold;

    /** 积分倍率(.5表示获得1.5倍积 */
    private BigDecimal pointsMultiplier;

    /** 专属客服 01*/
    private Integer exclusiveService;

    /** 优先发货 01*/
    private Integer priorityShipping;

    /** 生日礼包 01*/
    private Integer birthdayGift;

    /** 备注 */
    private String remark;

    /** 排序 */
    private Integer sort;

    /** 状态,0禁用 1启用用 */
    private Integer status;
}
