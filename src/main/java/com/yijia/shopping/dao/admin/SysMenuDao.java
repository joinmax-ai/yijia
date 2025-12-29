package com.yijia.shopping.dao.admin;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yijia.shopping.entity.admin.mysql.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysMenuDao extends BaseMapper<SysMenu> {

    /**
     * 根据用户ID查询用户拥有的菜
     */
    @Select("""
            SELECT DISTINCT m.* FROM sys_menu m
            INNER JOIN sys_role_menu rm ON m.id = rm.menu_id
            INNER JOIN sys_user_role ur ON rm.role_id = ur.role_id
            WHERE ur.user_id = #{userId} AND m.status = 1
            ORDER BY m.sort
            """)
    List<SysMenu> selectMenusByUserId(Long userId);

    /**
     * 根据用户ID查询用户的权限标识列表
     */
    @Select("""
            SELECT DISTINCT m.perms FROM sys_menu m
            INNER JOIN sys_role_menu rm ON m.id = rm.menu_id
            INNER JOIN sys_user_role ur ON rm.role_id = ur.role_id
            WHERE ur.user_id = #{userId} AND m.status = 1 AND m.perms IS NOT NULL AND m.perms != ''
            """)
    List<String> selectPermsByUserId(Long userId);

    /**
     * 查询款有权限标
     */
    @Select("SELECT DISTINCT perms FROM sys_menu WHERE status = 1 AND perms IS NOT NULL AND perms != ''")
    List<String> selectAllPerms();

    /**
     * 查询款有启用用的菜单
     */
    @Select("SELECT * FROM sys_menu WHERE status = 1 ORDER BY sort")
    List<SysMenu> selectAllMenus();
}
