package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 秒杀活动实体类 (Admin端)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_seckill_activity")
public class SysSeckillActivity extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 活动名称 */
    private String name;

    /** 活动图片 */
    private String image;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /** 状态,0未开始 1进行中 2已结束 */
    private Integer status;

    /** 备注 */
    private String remark;
}
