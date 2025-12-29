package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 品目信息/商品分类 (Admin端)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_category")
public class SysCategory extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 品目代码 */
    private String code;

    /** 品目名称 */
    private String name;

    /** 父级代码 */
    private String parentCode;

    /** 层级 */
    private Integer level;

    /** 是否有子 */
    private Boolean hasChild;

    /** 分类图标URL */
    private String icon;

    /** 排序 */
    private Integer sort;

    /** 状态：0禁用 1启用 */
    private Integer status;
}
