package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@TableName("sys_menu")
public class SysMenu implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 父菜单ID */
    private Long parentId;

    /** 菜单名称 */
    private String menuName;

    /** 菜单类型：M目录 C菜单 F按钮 */
    private String menuType;

    /** 路由地址 */
    private String path;

    /** 组件路径 */
    private String component;

    /** 权限标识 */
    private String perms;

    /** 菜单图标 */
    private String icon;

    /** 排序 */
    private Integer sort;

    /** 是否可见隐藏 1显示 */
    private Integer visible;

    /** 状态：0禁用 1启用用 */
    private Integer status;

    /** 创建*/
    private String createBy;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新*/
    private String updateBy;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 子菜*/
    @TableField(exist = false)
    private List<SysMenu> children = new ArrayList<>();
}
