package com.yijia.shopping.common.security;

import cn.dev33.satoken.stp.StpLogic;
import com.yijia.shopping.common.security.StpMemberUtil;

/**
 * Admin 多账号认证类型
 * 与默认的 StpUtil (用于 H5/小程序会员) 隔离
 * 
 * 使用方式：
 * - Admin 登录：StpAdminUtil.login(userId)
 * - Admin 校验：StpAdminUtil.checkLogin()
 * - Admin 获取ID：StpAdminUtil.getLoginIdAsLong()
 */
public class StpAdminUtil {

    /**
     * Admin 账号类型标识
     */
    public static final String TYPE = "admin";

    /**
     * 底层 StpLogic 对象
     * Sa-Token 会自动为 admin 类型生成 tokenName: "Authorization-admin"
     */
    public static StpLogic stpLogic = new StpLogic(TYPE);

    // =================== 获取 token 相关 ===================

    /**
     * 获取当前 Token
     */
    public static String getTokenValue() {
        return stpLogic.getTokenValue();
    }

    /**
     * 获取 Token 名称
     */
    public static String getTokenName() {
        return stpLogic.getTokenName();
    }

    // =================== 登录相关操作 ===================

    /**
     * 登录
     */
    public static void login(Object id) {
        stpLogic.login(id);
    }

    /**
     * 登录并设置有效期（秒）
     */
    public static void login(Object id, long timeout) {
        stpLogic.login(id, timeout);
    }

    /**
     * 判断当前是否登录
     */
    public static boolean isLogin() {
        return stpLogic.isLogin();
    }

    /**
     * 判断指定账号是否已经登录
     * @param loginId 账号id
     * @return 是否已登录
     */
    public static boolean isLogin(Object loginId) {
        return stpLogic.isLogin(loginId);
    }

    /**
     * 检验当前会话是否已经登录，如未登录则抛出异常
     */
    public static void checkLogin() {
        stpLogic.checkLogin();
    }

    /**
     * 登出
     */
    public static void logout() {
        stpLogic.logout();
    }

    /**
     * 获取当前登录用户的 ID
     */
    public static Object getLoginId() {
        return stpLogic.getLoginId();
    }

    /**
     * 获取当前登录用户的 ID（Long 类型）
     */
    public static long getLoginIdAsLong() {
        return stpLogic.getLoginIdAsLong();
    }

    /**
     * 获取当前登录用户的 ID（String 类型）
     */
    public static String getLoginIdAsString() {
        return stpLogic.getLoginIdAsString();
    }

    /**
     * 获取当前登录用户的 ID（Int 类型）
     */
    public static int getLoginIdAsInt() {
        return stpLogic.getLoginIdAsInt();
    }

    // =================== 踢人下线 ===================

    /**
     * 将指定账号踢下线
     */
    public static void kickout(Object loginId) {
        stpLogic.kickout(loginId);
    }

    /**
     * 将指定账号踢下线（根据设备）
     */
    public static void kickout(Object loginId, String device) {
        stpLogic.kickout(loginId, device);
    }

    // =================== Session 相关 ===================

    /**
     * 获取当前会话的 token session
     */
    public static cn.dev33.satoken.session.SaSession getTokenSession() {
        return stpLogic.getTokenSession();
    }

    /**
     * 获取指定 loginId 的 session
     */
    public static cn.dev33.satoken.session.SaSession getSessionByLoginId(Object loginId) {
        return stpLogic.getSessionByLoginId(loginId);
    }

    // =================== 权限相关 ===================

    /**
     * 判断当前账号是否含有指定权限
     */
    public static boolean hasPermission(String permission) {
        return stpLogic.hasPermission(permission);
    }

    /**
     * 校验当前账号是否有指定权限，无则抛出异常
     */
    public static void checkPermission(String permission) {
        stpLogic.checkPermission(permission);
    }

    /**
     * 校验当前账号是否有指定权限列表中的任意一个
     */
    public static void checkPermissionOr(String... permissions) {
        stpLogic.checkPermissionOr(permissions);
    }

    // =================== 角色相关 ===================

    /**
     * 判断当前账号是否有指定角色
     */
    public static boolean hasRole(String role) {
        return stpLogic.hasRole(role);
    }

    /**
     * 校验当前账号是否有指定角色，无则抛出异常
     */
    public static void checkRole(String role) {
        stpLogic.checkRole(role);
    }
}
