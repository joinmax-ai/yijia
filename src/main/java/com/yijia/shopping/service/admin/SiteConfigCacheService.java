package com.yijia.shopping.service.admin;

import com.yijia.shopping.common.util.RedisUtil;
import com.yijia.shopping.entity.common.SiteConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 网站配置缓存服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SiteConfigCacheService {

    private final SysConfigService sysConfigService;
    private final RedisUtil redisUtil;

    private static final String SITE_CONFIG_KEY = "site:config";
    private static final long CACHE_EXPIRE_HOURS = 24; // 缓存24小时

    /**
     * 获取网站配置（优先从缓存获取）
     */
    public SiteConfig getSiteConfig() {
        // 1. 先从缓存获取
        Object cached = redisUtil.get(SITE_CONFIG_KEY);
        if (cached instanceof SiteConfig) {
            log.debug("从缓存获取网站配置");
            return (SiteConfig) cached;
        }

        // 2. 缓存没有，从数据库加载
        log.debug("从数据库加载网站配置");
        SiteConfig config = loadFromDatabase();

        // 3. 存入缓存
        redisUtil.set(SITE_CONFIG_KEY, config, CACHE_EXPIRE_HOURS * 3600);

        return config;
    }

    /**
     * 从数据库加载配置
     */
    private SiteConfig loadFromDatabase() {
        SiteConfig config = new SiteConfig();

        config.setSiteName(getConfigValue("site.name", "商城"));
        config.setLogo(getConfigValue("site.logo", ""));
        config.setSiteDesc(getConfigValue("site.description", "欢迎光临"));
        config.setCopyright(getConfigValue("site.copyright", "Copyright © 2024 All Rights Reserved."));
        config.setIcp(getConfigValue("site.icp", ""));
        config.setServicePhone(getConfigValue("site.service.phone", ""));
        config.setServiceEmail(getConfigValue("site.service.email", ""));

        // SMS 配置
        config.setSmsCodeExpireSeconds(getIntConfigValue("sms.code.expire.seconds", 300)); // 默认5分钟
        config.setSmsCodeIntervalSeconds(getIntConfigValue("sms.code.interval.seconds", 60)); // 默认1分钟

        // 协议内容
        config.setPrivacyPolicy(getConfigValue("site.privacy_policy", ""));
        config.setUserAgreement(getConfigValue("site.user_agreement", ""));

        return config;
    }

    /**
     * 获取配置值
     */
    private String getConfigValue(String key, String defaultValue) {
        String value = sysConfigService.getConfigValue(key);
        if (value != null && !value.isEmpty()) {
            return value;
        }
        return defaultValue;
    }

    /**
     * 获取整数配置值
     */
    private Integer getIntConfigValue(String key, Integer defaultValue) {
        String value = sysConfigService.getConfigValue(key);
        if (value != null && !value.isEmpty()) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    /**
     * 刷新缓存（配置修改后调用）
     */
    public void refreshCache() {
        log.info("刷新网站配置缓存");
        redisUtil.delete(SITE_CONFIG_KEY);
        getSiteConfig(); // 重新加载并缓存
    }

    /**
     * 清除缓存
     */
    public void clearCache() {
        log.info("清除网站配置缓存");
        redisUtil.delete(SITE_CONFIG_KEY);
    }
}
