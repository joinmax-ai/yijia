package com.yijia.shopping.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 缓存配置属性类
 */
@Data
@Component
@ConfigurationProperties(prefix = "cache")
public class CacheProperties {

    /** 是否启用用二级缓存 */
    private boolean enableSecondCache = true;

    /** 是否启用用存储压缩 */
    private boolean useCompression = false;

    /** 是否分布式 */
    private boolean isDistributed = true;

    /** 全局缓存失效时间（秒） */
    private long expire = 3600;

    /** 线程池配置 */
    private Executor executor = new Executor();

    /** Caffeine配置 */
    private Caffeine caffeine = new Caffeine();

    /** Redis配置 */
    private Redis redis = new Redis();

    @Data
    public static class Executor {
        private int coreSize = 20;
        private int maxSize = 64;
        private int aliveTime = 30;
        private int queueCapacity = 1000;
    }

    @Data
    public static class Caffeine {
        /** 读取后过期时间（秒） */
        private long expireAfterAccess = 300;
        /** 写入后过期时间（秒） */
        private long expireAfterWrite = 600;
        /** 写入后刷新时间（秒） */
        private long refreshAfterWrite = 300;
        /** 初始化缓存大小 */
        private int initialCapacity = 100;
        /** 最大缓存容量 */
        private long maximumSize = 10000;
    }

    @Data
    public static class Redis {
        /** 缓存前缀 */
        private String keyPrefix = "emall:";
        /** 默认过期时间（秒） */
        private long defaultExpire = 3600;
        /** 商品缓存过期时间 */
        private long productExpire = 1800;
        /** 分类缓存过期时间 */
        private long categoryExpire = 7200;
        /** 首页缓存过期时间 */
        private long homeExpire = 600;
    }
}
