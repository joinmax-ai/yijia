package com.yijia.shopping.service.admin;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.util.PasswordUtils;
import com.yijia.shopping.dao.admin.SysUserDao;
import com.yijia.shopping.dao.admin.SysUserRoleDao;
import com.yijia.shopping.entity.admin.mysql.SysUser;
import com.yijia.shopping.entity.admin.mysql.SysUserRole;
import com.yijia.shopping.common.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.yijia.shopping.common.service.UserCacheService;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class SysUserService extends ServiceImpl<SysUserDao, SysUser> {

    private final SysUserRoleDao userRoleDao;
    private final FileStorageService fileStorageService;
    private final UserCacheService userCacheService;

    private static final Long ADMIN_ID = 1L;

    private void checkAdminProtection(Long userId) {
        if (ADMIN_ID.equals(userId)) {
            throw new RuntimeException("超级管理员账号不允许被修改或删除");
        }
    }

    public SysUser getByUsername(String username) {
        return lambdaQuery().eq(SysUser::getUsername, username).one();
    }

    @Override
    public boolean save(SysUser entity) {
        checkUnique(entity);
        entity.setPassword(PasswordUtils.encode(entity.getPassword())); // BCrypt加密
        return super.save(entity);
    }

    @Override
    public boolean updateById(SysUser entity) {
        // Admin账号可以修改基本信息（头像、昵称、手机号、邮箱等）
        // 但不能修改密码和权限（由resetPassword和assignRoles控制）
        checkUnique(entity);

        // 如果更新了头像，删除旧头像
        SysUser oldUser = getById(entity.getId());
        if (oldUser != null && entity.getAvatar() != null && !entity.getAvatar().equals(oldUser.getAvatar())) {
            if (oldUser.getAvatar() != null && !oldUser.getAvatar().isEmpty()) {
                try {
                    fileStorageService.delete(oldUser.getAvatar());
                } catch (Exception e) {
                    log.error("删除旧头像失败: " + oldUser.getAvatar(), e);
                }
            }
        }

        boolean result = super.updateById(entity);
        if (result) {
            // 同步更新缓存在
            SysUser updatedUser = getById(entity.getId());
            if (updatedUser != null) {
                userCacheService.cacheAdminUser(updatedUser);
            }
        }
        return result;
    }

    private void checkUnique(SysUser user) {
        if (lambdaQuery().eq(SysUser::getUsername, user.getUsername())
                .ne(user.getId() != null, SysUser::getId, user.getId()).count() > 0) {
            throw new RuntimeException("用户名已存在");
        }
        if (user.getPhone() != null && lambdaQuery().eq(SysUser::getPhone, user.getPhone())
                .ne(user.getId() != null, SysUser::getId, user.getId()).count() > 0) {
            throw new RuntimeException("手机号已存在");
        }
        if (user.getEmail() != null && lambdaQuery().eq(SysUser::getEmail, user.getEmail())
                .ne(user.getId() != null, SysUser::getId, user.getId()).count() > 0) {
            throw new RuntimeException("邮箱已存在");
        }
        if (user.getNickname() != null && lambdaQuery().eq(SysUser::getNickname, user.getNickname())
                .ne(user.getId() != null, SysUser::getId, user.getId()).count() > 0) {
            throw new RuntimeException("昵称已存在");
        }
    }

    @Override
    @Transactional
    public boolean removeById(java.io.Serializable id) {
        checkAdminProtection((Long) id);

        // 删除头像文件
        SysUser user = getById(id);
        if (user != null && user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            try {
                fileStorageService.delete(user.getAvatar());
            } catch (Exception e) {
                log.error("删除用户头像失败: " + user.getAvatar(), e);
            }
        }

        userRoleDao.delete(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, id));
        return super.removeById(id);
    }

    public void resetPassword(Long userId, String password) {
        checkAdminProtection(userId);
        SysUser user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setPassword(PasswordUtils.encode(password));
        updateById(user);
    }

    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        checkAdminProtection(userId);
        userRoleDao.delete(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId));
        for (Long roleId : roleIds) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            userRoleDao.insert(userRole);
        }
    }

    public List<Long> getRoleIds(Long userId) {
        return userRoleDao
                .selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId))
                .stream().map(SysUserRole::getRoleId).collect(java.util.stream.Collectors.toList());
    }
}
