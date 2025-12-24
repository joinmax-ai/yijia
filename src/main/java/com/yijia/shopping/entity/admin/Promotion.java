package com.yijia.shopping.entity.admin;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 促销活动实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_promotion")
public class Promotion extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 活动名称 */
    private String name;

    /** 活动类型：FULL_REDUCTION满减 DISCOUNT折扣 FLASH_SALE限时特价 */
    private String type;

    /** 活动规则JSON */
    private String rules;

    /** 适用范围：all全场 category分类 product商品 */
    private String scope;

    /** 适用范围值（分类ID或商品ID，号分隔*/
    private String scopeValue;

    /** 款始时*/
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /** 优惠金额/折扣*/
    private java.math.BigDecimal discount;

    /** 款低消费金*/
    private java.math.BigDecimal minAmount;

    /** 使用次数限制不限*/
    private Integer useLimit;

    /** 已使用次*/
    private Integer usedCount;

    /** 状态,0禁用 1启用用 */
    private Integer status;

    /** 活动描述 */
    private String description;

    /** 备注 */
    private String remark;
}
