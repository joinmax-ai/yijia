package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典数据实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict_data")
public class SysDictData extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 字典类型 */
    private String dictType;

    /** 字典标签 */
    private String dictLabel;

    /** 字典键1款*/
    private String dictValue;

    /** 排序 */
    private Integer sort;

    /** CSS样式 */
    private String cssClass;

    /** 状态：0禁用 1启用用 */
    private Integer status;

    /** 是否默认款1*/
    private Integer isDefault;

    /** 备注 */
    private String remark;
}
