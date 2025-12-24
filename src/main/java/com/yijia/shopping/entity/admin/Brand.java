package com.yijia.shopping.entity.admin;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 品牌实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_brand")
public class Brand extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 品牌名称 */
    private String name;

    /** 品牌Logo */
    private String logo;

    /** 品牌首字*/
    private String firstLetter;

    /** 排序 */
    private Integer sort;

    /** 状态,1启用用 0禁用 */
    private Integer status;
}
