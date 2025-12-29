package com.yijia.shopping.common.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.yijia.shopping.common.security.StpMemberUtil;
import com.yijia.shopping.common.security.StpAdminUtil;
import com.yijia.shopping.dao.admin.SysMenuDao;
import com.yijia.shopping.dao.admin.SysUserDao;
import com.yijia.shopping.dao.h5.MemberDao;
import com.yijia.shopping.entity.admin.mysql.SysMenu;
import com.yijia.shopping.entity.admin.mysql.SysUser;
import com.yijia.shopping.entity.h5.mysql.Member;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户缓存服务
 * 缓存用户信息，减少数据库查询
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserCacheService {

    private final TwoLevelCacheService cacheService;
    private final SysUserDao sysUserDao;
    private final MemberDao memberDao;
    private final SysMenuDao menuDao;

    // 缓存key前缀
    private static final String CACHE_ADMIN_USER = "user:admin:";
    private static final String CACHE_H5_MEMBER = "user:member:";
    private static final String CACHE_ADMIN_MENUS = "user:admin:menus:";

    // 缓存时间（秒
    private static final long CACHE_TTL = 1800; // 30分钟

    /**
     * 获取后台用户信息（带缓存在
     */
    public SysUser getAdminUser(Long userId) {
        String cacheKey = CACHE_ADMIN_USER + userId;

        String cached = cacheService.getOrLoad(cacheKey, CACHE_TTL, "long", () -> {
            SysUser user = sysUserDao.selectById(userId);
            if (user != null) {
                user.setPassword(null); // 不缓存密
                return JSON.toJSONString(user);
            }
            return null;
        });

        return cached != null ? JSON.parseObject(cached, SysUser.class) : null;
    }

    /**
     * 获取H5会员信息（带缓存在
     */
    public Member getMember(Long memberId) {
        String cacheKey = CACHE_H5_MEMBER + memberId;

        String cached = cacheService.getOrLoad(cacheKey, CACHE_TTL, "long", () -> {
            Member member = memberDao.selectById(memberId);
            if (member != null) {
                member.setPassword(null); // 不缓存密
                return JSON.toJSONString(member);
            }
            return null;
        });

        return cached != null ? JSON.parseObject(cached, Member.class) : null;
    }

    /**
     * 缓存后台用户信息
     */
    public void cacheAdminUser(SysUser user) {
        if (user == null || user.getId() == null) {
            return;
        }
        String cacheKey = CACHE_ADMIN_USER + user.getId();
        SysUser cached = new SysUser();
        cached.setId(user.getId());
        cached.setUsername(user.getUsername());
        cached.setNickname(user.getNickname());
        cached.setAvatar(user.getAvatar());
        cached.setPhone(user.getPhone());
        cached.setEmail(user.getEmail());
        cached.setStatus(user.getStatus());
        cached.setRoleId(user.getRoleId());
        // 不缓存密
        cacheService.set(cacheKey, JSON.toJSONString(cached), CACHE_TTL, "long");
        log.debug("缓存后台用户: {}", user.getUsername());
    }

    /**
     * 缓存H5会员信息
     */
    public void cacheMember(Member member) {
        if (member == null || member.getId() == null) {
            return;
        }
        String cacheKey = CACHE_H5_MEMBER + member.getId();
        Member cached = new Member();
        cached.setId(member.getId());
        cached.setPhone(member.getPhone());
        cached.setNickname(member.getNickname());
        cached.setAvatar(member.getAvatar());
        cached.setStatus(member.getStatus());
        // 不缓存密
        cacheService.set(cacheKey, JSON.toJSONString(cached), CACHE_TTL, "long");
        log.debug("缓存H5会员: {}", member.getPhone());
    }

    /**
     * 清除后台用户缓存在
     */
    public void clearAdminUserCache(Long userId) {
        String cacheKey = CACHE_ADMIN_USER + userId;
        cacheService.delete(cacheKey, "long");
        log.debug("清除后台用户缓存: {}", userId);
    }

    /**
     * 清除H5会员缓存在
     */
    public void clearMemberCache(Long memberId) {
        String cacheKey = CACHE_H5_MEMBER + memberId;
        cacheService.delete(cacheKey, "long");
        log.debug("清除H5会员缓存: {}", memberId);
    }

    // ================== 用户菜单缓存 ==================

    /**
     * 获取后台用户菜单（带缓存在
     * 返回菜单树结
     */
    public List<SysMenu> getAdminUserMenus(Long userId) {
        String cacheKey = CACHE_ADMIN_MENUS + userId;

        String cached = cacheService.getOrLoad(cacheKey, CACHE_TTL, "long", () -> {
            // 查询用户拥有的菜单
            List<SysMenu> menus = menuDao.selectMenusByUserId(userId);
            if (menus != null && !menus.isEmpty()) {
                // 构建菜单
                List<SysMenu> menuTree = buildMenuTree(menus);
                return JSON.toJSONString(menuTree);
            }
            return null;
        });

        if (cached != null) {
            return JSON.parseObject(cached, new TypeReference<List<SysMenu>>() {
            });
        }
        return new ArrayList<>();
    }

    /**
     * 获取款有菜单（超级管理员使用）
     */
    public List<SysMenu> getAllMenus() {
        List<SysMenu> menus = menuDao.selectAllMenus();
        return buildMenuTree(menus);
    }

    /**
     * 缓存后台用户菜单
     */
    public void cacheAdminUserMenus(Long userId, List<SysMenu> menus) {
        if (userId == null || menus == null) {
            return;
        }
        String cacheKey = CACHE_ADMIN_MENUS + userId;
        cacheService.set(cacheKey, JSON.toJSONString(menus), CACHE_TTL, "long");
        log.debug("缓存后台用户菜单: userId={}", userId);
    }

    /**
     * 清除后台用户菜单缓存在
     */
    public void clearAdminUserMenusCache(Long userId) {
        String cacheKey = CACHE_ADMIN_MENUS + userId;
        cacheService.delete(cacheKey, "long");
        log.debug("清除后台用户菜单缓存: {}", userId);
    }

    /**
     * 构建菜单
     */
    private List<SysMenu> buildMenuTree(List<SysMenu> menus) {
        List<SysMenu> result = new ArrayList<>();
        List<Long> menuIds = new ArrayList<>();

        for (SysMenu menu : menus) {
            menuIds.add(menu.getId());
        }

        for (SysMenu menu : menus) {
            // 如果父ID不在列表中，则为顶级节点
            if (!menuIds.contains(menu.getParentId())) {
                buildChildren(menus, menu);
                result.add(menu);
            }
        }

        // 如果没有找到顶级节点，直接返回原列表
        if (result.isEmpty()) {
            return menus;
        }
        return result;
    }

    /**
     * 递归构建子菜
     */
    private void buildChildren(List<SysMenu> menus, SysMenu parent) {
        List<SysMenu> children = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (parent.getId().equals(menu.getParentId())) {
                buildChildren(menus, menu);
                children.add(menu);
            }
        }
        parent.setChildren(children);
    }

    // ================== 在线用户管理 ==================

    private static final String ONLINE_ADMIN_KEY = "online:admin";
    private static final String ONLINE_MEMBER_KEY = "online:member";

    /**
     * 添加在线后台用户
     */
    public void addOnlineAdminUser(Long userId) {
        cacheService.addToSet(ONLINE_ADMIN_KEY, String.valueOf(userId));
        log.debug("添加在线后台用户: {}", userId);
    }

    /**
     * 移除在线后台用户
     */
    public void removeOnlineAdminUser(Long userId) {
        cacheService.removeFromSet(ONLINE_ADMIN_KEY, String.valueOf(userId));
        log.debug("移除在线后台用户: {}", userId);
    }

    /**
     * 获取在线后台用户ID列表
     */
    public List<Long> getOnlineAdminUserIds() {
        var members = cacheService.getSetMembers(ONLINE_ADMIN_KEY);
        return members.stream()
                .map(Long::valueOf)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 获取在线后台用户列表（含用户信息
     * 同时清理已过期的用户
     */
    public List<SysUser> getOnlineAdminUsers() {
        List<Long> userIds = getOnlineAdminUserIds();
        List<SysUser> users = new ArrayList<>();
        for (Long userId : userIds) {
            // 检查用户session是否仍然有效
            if (!StpAdminUtil.isLogin(userId)) {
                // token已过期，从在线列表移
                removeOnlineAdminUser(userId);
                continue;
            }
            SysUser user = getAdminUser(userId);
            if (user != null) {
                users.add(user);
            }
        }
        return users;
    }

    /**
     * 踢出后台用户
     */
    public void kickAdminUser(Long userId) {
        removeOnlineAdminUser(userId);
        clearAdminUserCache(userId);
        clearAdminUserMenusCache(userId);
        // 使用 Sa-Token 踢出用户
        com.yijia.shopping.common.security.StpAdminUtil.kickout(userId);
        log.info("踢出后台用户: {}", userId);
    }

    /**
     * 添加在线H5会员
     */
    public void addOnlineMember(Long memberId) {
        cacheService.addToSet(ONLINE_MEMBER_KEY, String.valueOf(memberId));
        log.debug("添加在线H5会员: {}", memberId);
    }

    /**
     * 移除在线H5会员
     */
    public void removeOnlineMember(Long memberId) {
        cacheService.removeFromSet(ONLINE_MEMBER_KEY, String.valueOf(memberId));
        log.debug("移除在线H5会员: {}", memberId);
    }

    /**
     * 获取在线H5会员ID列表
     */
    public List<Long> getOnlineMemberIds() {
        var members = cacheService.getSetMembers(ONLINE_MEMBER_KEY);
        return members.stream()
                .map(Long::valueOf)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 获取在线H5会员列表（含用户信息
     * 同时清理已过期的用户
     */
    public List<Member> getOnlineMembers() {
        List<Long> memberIds = getOnlineMemberIds();
        List<Member> members = new ArrayList<>();
        for (Long memberId : memberIds) {
            // 检查用户session是否仍然有效
            if (!StpMemberUtil.isLogin(memberId)) {
                // token已过期，从在线列表移
                removeOnlineMember(memberId);
                continue;
            }
            Member member = getMember(memberId);
            if (member != null) {
                members.add(member);
            }
        }
        return members;
    }

    /**
     * 踢出H5会员
     */
    public void kickMember(Long memberId) {
        removeOnlineMember(memberId);
        clearMemberCache(memberId);
        // 使用 Sa-Token 踢出用户
        StpMemberUtil.kickout(memberId);
        log.info("踢出H5会员: {}", memberId);
    }
}
