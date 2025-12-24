package com.yijia.shopping.common.util;

import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import jakarta.servlet.http.HttpServletRequest;

/**
 * User-Agent解析工具
 */
public class UserAgentUtils {

    /**
     * 获取用户代理信息
     */
    public static UserAgent getUserAgent(HttpServletRequest request) {
        String userAgentStr = request.getHeader("User-Agent");
        return UserAgentUtil.parse(userAgentStr);
    }

    /**
     * 获取浏览器名
     */
    public static String getBrowserName(HttpServletRequest request) {
        UserAgent ua = getUserAgent(request);
        if (ua == null || ua.getBrowser() == null) {
            return "Unknown";
        }
        String browser = ua.getBrowser().getName();
        String version = ua.getVersion();
        if (version != null && !version.isEmpty()) {
            // 只取主版本号
            String majorVersion = version.split("\\.")[0];
            return browser + " " + majorVersion;
        }
        return browser;
    }

    /**
     * 获取操作系统名称
     */
    public static String getOsName(HttpServletRequest request) {
        UserAgent ua = getUserAgent(request);
        if (ua == null || ua.getOs() == null) {
            return "Unknown";
        }
        return ua.getOs().getName();
    }

    /**
     * 获取设备名称
     */
    public static String getDeviceName(HttpServletRequest request) {
        UserAgent ua = getUserAgent(request);
        if (ua == null) {
            return "Unknown";
        }
        if (ua.isMobile()) {
            return "Mobile";
        }
        return ua.getPlatform() != null ? ua.getPlatform().getName() : "Desktop";
    }

    /**
     * 判断是否移动设备
     */
    public static boolean isMobile(HttpServletRequest request) {
        UserAgent ua = getUserAgent(request);
        return ua != null && ua.isMobile();
    }
}
