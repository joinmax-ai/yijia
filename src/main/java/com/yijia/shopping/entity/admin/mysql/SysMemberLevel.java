package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 会员等级实体类 (Admin端)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_member_level")
public class SysMemberLevel extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 等级代码 */
    private String code;

    /** 等级名称 */
    private String name;

    /** 等级图标 */
    private String icon;

    /** 最低成长值 */
    private Integer growthValue;

    /** 折扣率 0.95表示95折 */
    private BigDecimal discountRate;

    /** 包邮门槛(0表示无门槛包邮) */
    private BigDecimal freeShippingThreshold;

    /** 积分倍率(1.5表示获得1.5倍积分) */
    private BigDecimal pointsMultiplier;

    /** 专属客服 0无 1有 */
    private Integer exclusiveService;

    /** 优先发货 0无 1有 */
    private Integer priorityShipping;

    /** 生日礼包 0无 1有 */
    private Integer birthdayGift;

    /** 备注 */
    private String remark;

    /** 排序 */
    private Integer sort;

    /** 状态,0禁用 1启用 */
    private Integer status;
}
