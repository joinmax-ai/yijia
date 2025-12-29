package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 行政区域实体类 (Admin端)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_region")
public class SysRegion extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 区域代码 */
    private String code;

    /** 区域名称 */
    private String name;

    /** 父级代码 */
    private String parentCode;

    /** 层级 1省 2市 3区县 */
    private Integer level;

    /** 排序 */
    private Integer sort;
}
