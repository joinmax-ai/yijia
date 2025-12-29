package com.yijia.shopping.entity.admin.mysql;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * 用户与角色关
 */
@Data
@TableName("sys_user_role")
public class SysUserRole {

    /** 用户ID */
    private Long userId;

    /** 角色ID */
    private Long roleId;
}
