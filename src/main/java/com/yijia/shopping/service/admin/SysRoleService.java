package com.yijia.shopping.service.admin;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.service.CacheInvalidationPublisher;
import com.yijia.shopping.dao.admin.SysRoleDao;
import com.yijia.shopping.dao.admin.SysRoleMenuDao;
import com.yijia.shopping.entity.admin.mysql.SysRole;
import com.yijia.shopping.entity.admin.mysql.SysRoleMenu;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleService extends ServiceImpl<SysRoleDao, SysRole> {

    private final SysRoleMenuDao roleMenuDao;
    private final CacheInvalidationPublisher cacheInvalidationPublisher;

    public SysRole getByRoleKey(String roleKey) {
        return lambdaQuery().eq(SysRole::getRoleKey, roleKey).one();
    }

    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        roleMenuDao.delete(new LambdaQueryWrapper<SysRoleMenu>()
                .eq(SysRoleMenu::getRoleId, roleId));
        for (Long menuId : menuIds) {
            SysRoleMenu roleMenu = new SysRoleMenu();
            roleMenu.setRoleId(roleId);
            roleMenu.setMenuId(menuId);
            roleMenuDao.insert(roleMenu);
        }

        // 广播清除权限缓存到所有节点
        cacheInvalidationPublisher.publishClearByPattern("permissionCache", "role:" + roleId);
        log.info("角色 {} 权限已变更，已广播缓存失效消息", roleId);
    }

    public List<Long> getMenuIds(Long roleId) {
        return roleMenuDao
                .selectList(new LambdaQueryWrapper<SysRoleMenu>()
                        .eq(SysRoleMenu::getRoleId, roleId))
                .stream().map(SysRoleMenu::getMenuId).collect(java.util.stream.Collectors.toList());
    }
}
