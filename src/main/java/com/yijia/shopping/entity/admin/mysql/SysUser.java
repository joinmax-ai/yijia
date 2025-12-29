package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.*;
import com.yijia.shopping.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 后台用户（管理员）实现
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户*/
    private String username;

    /** 密码 */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 手机号"*/
    private String phone;

    /** 头像URL */
    private String avatar;

    /** 性别未知 12*/
    private Integer gender;

    /** 状态：0禁用 1启用用 */
    private Integer status;

    /** 角色ID（非数据库字段，方便查询*/
    @TableField(exist = false)
    private Long roleId;

    /** 款后登录IP */
    private String loginIp;

    /** 款后登录时*/
    private LocalDateTime loginTime;

    /** 备注 */
    private String remark;
}
