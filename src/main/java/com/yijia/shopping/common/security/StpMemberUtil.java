package com.yijia.shopping.common.security;

import cn.dev33.satoken.stp.StpLogic;

/**
 * Member (会员) 端 Sa-Token 工具类
 * 用于 H5、App、小程序等会员端的登录认证
 */
public class StpMemberUtil {
    
    /**
     * 账号类型标识
     */
    public static final String TYPE = "member";
    
    /**
     * 底层 SaTokenLogic 对象，所有操作都基于它
     * Sa-Token 会自动为 member 类型生成 tokenName: "Authorization-member"
     */
    public static StpLogic stpLogic = new StpLogic(TYPE);
    
    /**
     * 获取当前 StpLogic 对象
     */
    public static StpLogic getStpLogic() {
        return stpLogic;
    }
    
    /**
     * 会员登录，并指定登录设备类型
     * @param id 会员id
     */
    public static void login(Object id) {
        stpLogic.login(id);
    }
    
    /**
     * 会员登出
     */
    public static void logout() {
        stpLogic.logout();
    }
    
    /**
     * 检查当前会话是否已经登录
     */
    public static void checkLogin() {
        stpLogic.checkLogin();
    }
    
    /**
     * 判断当前会话是否已经登录
     * @return 是否已登录
     */
    public static boolean isLogin() {
        return stpLogic.isLogin();
    }
    
    /**
     * 获取当前会员id
     * @return 会员id
     */
    public static Object getLoginId() {
        return stpLogic.getLoginId();
    }
    
    /**
     * 获取当前会员id，并转换为Long类型
     * @return 会员id
     */
    public static Long getLoginIdAsLong() {
        return stpLogic.getLoginIdAsLong();
    }
    
    /**
     * 获取当前会话的token值
     * @return token值
     */
    public static String getTokenValue() {
        return stpLogic.getTokenValue();
    }
    
    /**
     * 获取当前会话的token名称
     * @return token名称
     */
    public static String getTokenName() {
        return stpLogic.getTokenName();
    }
    
    /**
     * 检查当前会员是否拥有指定角色
     * @param role 角色标识
     */
    public static void checkRole(String role) {
        stpLogic.checkRole(role);
    }
    
    /**
     * 检查当前会员是否拥有指定权限
     * @param permission 权限标识
     */
    public static void checkPermission(String permission) {
        stpLogic.checkPermission(permission);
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
     * 踢人下线
     * @param loginId 账号id
     */
    public static void kickout(Object loginId) {
        stpLogic.kickout(loginId);
    }

    /**
     * 获取当前会话的Session
     * @return Session对象
     */
    public static cn.dev33.satoken.session.SaSession getSession() {
        return stpLogic.getSession();
    }
    /**
     * 获取当前登录用户的 ID（String 类型）
     * @return 会员id
     */
    public static String getLoginIdAsString() {
        return stpLogic.getLoginIdAsString();
    }
}
