package com.yijia.shopping.common.security;

import cn.dev33.satoken.stp.StpInterface;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.dao.admin.SysMenuDao;
import com.yijia.shopping.dao.admin.SysRoleDao;
import com.yijia.shopping.dao.admin.SysUserRoleDao;
import com.yijia.shopping.entity.admin.mysql.SysRole;
import com.yijia.shopping.entity.admin.mysql.SysUserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Sa-Token 权限接口实现（支持多账号类型）
 * 根据 loginType 区分 Admin 和 Member 的权限查询
 */
@Slf4j
@Component
@Primary
@RequiredArgsConstructor
public class StpInterfaceMultiType implements StpInterface {

    private final SysMenuDao menuDao;
    private final SysUserRoleDao userRoleDao;
    private final SysRoleDao roleDao;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // 只有 Admin 类型需要查询权限
        if (!StpAdminUtil.TYPE.equals(loginType)) {
            // Member 用户不需要权限校验（返回空列表）
            return new ArrayList<>();
        }

        Long userId = Long.valueOf(loginId.toString());

        // 检查是否是超级管理员（id=1）或拥有 admin 角色
        List<String> roleKeys = getRoleList(loginId, loginType);
        if (userId == 1L || roleKeys.contains("admin")) {
            log.debug("Admin用户 {} 是超级管理员，拥有全权限", userId);
            List<String> perms = new ArrayList<>();
            perms.add("*");
            return perms;
        }

        // 普通管理员查询其拥有的权限
        List<String> perms = menuDao.selectPermsByUserId(userId);
        log.debug("Admin用户 {} 的权限列表: {}", userId, perms);
        return perms;
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        // 只有 Admin 类型需要查询角色
        if (!StpAdminUtil.TYPE.equals(loginType)) {
            return new ArrayList<>();
        }

        Long userId = Long.valueOf(loginId.toString());

        // 查询用户的角色ID列表
        List<SysUserRole> userRoles = userRoleDao.selectList(
                new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId));

        if (userRoles.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询角色的 roleKey
        List<Long> roleIds = userRoles.stream()
                .map(SysUserRole::getRoleId)
                .collect(Collectors.toList());

        List<SysRole> roles = roleDao.selectList(
                new LambdaQueryWrapper<SysRole>()
                        .in(SysRole::getId, roleIds)
                        .eq(SysRole::getStatus, 1));

        List<String> roleKeys = roles.stream()
                .map(SysRole::getRoleKey)
                .collect(Collectors.toList());

        log.debug("Admin用户 {} 的角色列表: {}", userId, roleKeys);
        return roleKeys;
    }
}
