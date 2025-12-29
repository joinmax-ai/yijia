package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 广告实体类 (Admin端)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_advertisement")
public class SysAdvertisement extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 广告名称 */
    private String name;

    /** 广告位置 */
    private String position;

    /** 图片URL */
    private String image;

    /** 跳转链接 */
    private String link;

    /** 链接类型 0无链接 1商品 2分类 3外部链接 */
    private Integer linkType;

    /** 链接值 */
    private String linkValue;

    /** 排序 */
    private Integer sort;

    /** 状态,1启用 0禁用 */
    private Integer status;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
