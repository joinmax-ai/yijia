package com.yijia.shopping.service.admin;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yijia.shopping.dao.admin.SysMenuDao;
import com.yijia.shopping.entity.admin.mysql.SysMenu;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysMenuService extends ServiceImpl<SysMenuDao, SysMenu> {

    public List<SysMenu> listAllMenus() {
        return lambdaQuery().eq(SysMenu::getStatus, 1).orderByAsc(SysMenu::getSort).list();
    }

    public List<SysMenu> getMenuTree() {
        List<SysMenu> allMenus = listAllMenus();
        return buildTree(allMenus);
    }

    private List<SysMenu> buildTree(List<SysMenu> menus) {
        List<SysMenu> returnList = new java.util.ArrayList<>();
        List<Long> tempList = new java.util.ArrayList<>();

        for (SysMenu dept : menus) {
            tempList.add(dept.getId());
        }

        for (SysMenu menu : menus) {
            // If parent is not in the list, it's a top level node
            if (!tempList.contains(menu.getParentId())) {
                recursionFn(menus, menu);
                returnList.add(menu);
            }
        }

        if (returnList.isEmpty()) {
            return menus;
        }
        return returnList;
    }

    private void recursionFn(List<SysMenu> list, SysMenu t) {
        // Simple recursion to find children
        List<SysMenu> childList = getChildList(list, t);
        t.setChildren(childList);
        for (SysMenu tChild : childList) {
            if (hasChild(list, tChild)) {
                recursionFn(list, tChild);
            }
        }
    }

    private List<SysMenu> getChildList(List<SysMenu> list, SysMenu t) {
        List<SysMenu> tlist = new java.util.ArrayList<>();
        for (SysMenu n : list) {
            if (n.getParentId() != null && n.getParentId().equals(t.getId())) {
                tlist.add(n);
            }
        }
        return tlist;
    }

    private boolean hasChild(List<SysMenu> list, SysMenu t) {
        return getChildList(list, t).size() > 0;
    }

    public List<SysMenu> getChildrenByParentId(Long parentId) {
        return lambdaQuery().eq(SysMenu::getParentId, parentId).eq(SysMenu::getStatus, 1).orderByAsc(SysMenu::getSort)
                .list();
    }
}
