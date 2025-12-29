package com.yijia.shopping.common.config;

import cn.dev33.satoken.stp.StpInterface;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.dao.admin.SysMenuDao;
import com.yijia.shopping.dao.admin.SysRoleDao;
import com.yijia.shopping.dao.admin.SysUserRoleDao;
import com.yijia.shopping.entity.admin.mysql.SysRole;
import com.yijia.shopping.entity.admin.mysql.SysUserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Sa-Token 权限数据提供者实现
 * 用于提供用户的权限和角色信息
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final SysMenuDao menuDao;
    private final SysUserRoleDao userRoleDao;
    private final SysRoleDao roleDao;

    /**
     * 获取用户的权限列表
     * 如果用户拥有admin角色，返回全权限制
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        Long userId = Long.valueOf(loginId.toString());

        // 检查是否是超级管理员账id=1) 拥有admin角色
        List<String> roleKeys = getRoleList(loginId, loginType);
        if (userId == 1L || roleKeys.contains("admin")) {
            // 超级管理员拥有全权限制
            log.debug("用户 {} 是超级管理员，拥有全权限", userId);
            List<String> perms = new ArrayList<>();
            perms.add("*");
            return perms;
        }

        // 普通用户查询其拥有的权
        List<String> perms = menuDao.selectPermsByUserId(userId);
        log.debug("用户 {} 的权限列表 {}", userId, perms);
        return perms;
    }

    /**
     * 获取用户的角色列表
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        Long userId = Long.valueOf(loginId.toString());

        // 查询用户的角色ID列表
        List<SysUserRole> userRoles = userRoleDao.selectList(
                new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId));

        if (userRoles.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询角色的roleKey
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

        log.debug("用户 {} 的角色列表 {}", userId, roleKeys);
        return roleKeys;
    }
}
