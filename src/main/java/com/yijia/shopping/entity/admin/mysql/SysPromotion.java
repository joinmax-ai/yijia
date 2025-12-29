package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 促销活动实体类 (Admin端)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_promotion")
public class SysPromotion extends BaseEntity {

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

    /** 适用范围值（分类ID或商品ID，逗号分隔） */
    private String scopeValue;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /** 优惠金额/折扣 */
    private BigDecimal discount;

    /** 最低消费金额 */
    private BigDecimal minAmount;

    /** 使用次数限制 0不限 */
    private Integer useLimit;

    /** 已使用次数 */
    private Integer usedCount;

    /** 状态,0禁用 1启用 */
    private Integer status;

    /** 活动描述 */
    private String description;

    /** 备注 */
    private String remark;
}
