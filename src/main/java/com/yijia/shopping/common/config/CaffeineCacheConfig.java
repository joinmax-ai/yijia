package com.yijia.shopping.common.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.concurrent.TimeUnit;

/**
 * Caffeine本地缓存配置
 * 使用本地缓存可以减少对Redis的访问，提高性能
 */
@Configuration
@EnableCaching
public class CaffeineCacheConfig {

    /**
     * 默认缓存管理
     * 配置：最000条记录，写入分钟过期
     */
    @Bean
    @Primary
    public CacheManager caffeineCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
                // 款大缓存条
                .maximumSize(1000)
                // 写入后过期时
                .expireAfterWrite(5, TimeUnit.MINUTES)
                // 初始容量
                .initialCapacity(100)
                // 款启用统
                .recordStats());
        return cacheManager;
    }

    /**
     * 短期缓存管理器（1分钟过期
     * 适用于频繁变化的数据
     */
    @Bean("shortTermCacheManager")
    public CacheManager shortTermCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(1, TimeUnit.MINUTES)
                .initialCapacity(50)
                .recordStats());
        return cacheManager;
    }

    /**
     * 长期缓存管理器（30分钟过期
     * 适用于不常变化的数据，如分类、品牌等
     */
    @Bean("longTermCacheManager")
    public CacheManager longTermCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(30, TimeUnit.MINUTES)
                .initialCapacity(50)
                .recordStats());
        return cacheManager;
    }
}
