package com.yijia.shopping.common.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yijia.shopping.common.model.CacheInvalidationMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import java.util.Collection;

/**
 * 缓存失效消息监听器
 * 监听 Redis Pub/Sub 频道，收到消息后清除本地 Caffeine 缓存
 */
@Slf4j
@Component
public class CacheInvalidationListener implements MessageListener {

    @Autowired
    private CacheManager caffeineCacheManager;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            // 反序列化消息
            String body = new String(message.getBody());
            log.debug("收到缓存失效消息原始内容: {}", body);

            CacheInvalidationMessage invalidationMessage = objectMapper.readValue(body, CacheInvalidationMessage.class);

            // 处理缓存失效
            handleCacheInvalidation(invalidationMessage);

        } catch (Exception e) {
            log.error("处理缓存失效消息失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 处理缓存失效
     */
    private void handleCacheInvalidation(CacheInvalidationMessage message) {
        String cacheName = message.getCacheName();

        // 处理全部缓存清除
        if ("*".equals(cacheName)) {
            clearAllCaches();
            return;
        }

        // 处理指定缓存清除
        Cache cache = caffeineCacheManager.getCache(cacheName);
        if (cache == null) {
            log.warn("缓存不存在: {}", cacheName);
            return;
        }

        if (message.isClearAll()) {
            // 清除整个缓存
            cache.clear();
            log.info("已清除本地缓存: {}", cacheName);
        } else if (message.getKeyPattern() != null) {
            // 按 Key 清除
            cache.evict(message.getKeyPattern());
            log.info("已清除本地缓存项: cacheName={}, key={}", cacheName, message.getKeyPattern());
        }
    }

    /**
     * 清除所有本地缓存
     */
    private void clearAllCaches() {
        Collection<String> cacheNames = caffeineCacheManager.getCacheNames();
        for (String cacheName : cacheNames) {
            Cache cache = caffeineCacheManager.getCache(cacheName);
            if (cache != null) {
                cache.clear();
                log.info("已清除本地缓存: {}", cacheName);
            }
        }
        log.info("所有本地缓存已清除，共 {} 个", cacheNames.size());
    }
}
