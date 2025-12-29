package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 帮助中心分类实体类 (Admin端)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_help_category")
public class SysHelpCategory extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类名称 */
    private String name;

    /** 图标 */
    private String icon;

    /** 排序 */
    private Integer sort;

    /** 状态,0禁用 1启用 */
    private Integer status;
}
