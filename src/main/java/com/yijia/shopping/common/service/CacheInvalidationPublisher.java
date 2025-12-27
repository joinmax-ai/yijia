package com.yijia.shopping.common.service;

import com.yijia.shopping.common.model.CacheInvalidationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * 缓存失效消息发布者
 * 通过 Redis Pub/Sub 广播缓存失效消息到所有节点
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheInvalidationPublisher {

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * Redis Pub/Sub 频道名称
     */
    public static final String CACHE_INVALIDATION_CHANNEL = "cache:invalidation";

    /**
     * 当前节点标识（用于避免重复处理）
     */
    private static final String NODE_ID = UUID.randomUUID().toString();

    /**
     * 发送缓存失效消息
     *
     * @param cacheName  缓存名称
     * @param keyPattern Key模式（可选）
     */
    public void publishInvalidation(String cacheName, String keyPattern) {
        CacheInvalidationMessage message = new CacheInvalidationMessage(
                cacheName,
                keyPattern,
                keyPattern == null,
                NODE_ID);
        publishMessage(message);
    }

    /**
     * 发送全量清除消息
     *
     * @param cacheName 缓存名称，使用 "*" 表示所有缓存
     */
    public void publishClearAll(String cacheName) {
        CacheInvalidationMessage message = CacheInvalidationMessage.clearAll(cacheName);
        message.setSourceNodeId(NODE_ID);
        publishMessage(message);
    }

    /**
     * 发送按模式清除消息
     *
     * @param cacheName  缓存名称
     * @param keyPattern Key模式
     */
    public void publishClearByPattern(String cacheName, String keyPattern) {
        CacheInvalidationMessage message = CacheInvalidationMessage.clearByPattern(cacheName, keyPattern);
        message.setSourceNodeId(NODE_ID);
        publishMessage(message);
    }

    /**
     * 发布消息到 Redis
     */
    private void publishMessage(CacheInvalidationMessage message) {
        try {
            redisTemplate.convertAndSend(CACHE_INVALIDATION_CHANNEL, message);
            log.info("缓存失效消息已发布: cacheName={}, keyPattern={}, clearAll={}",
                    message.getCacheName(), message.getKeyPattern(), message.isClearAll());
        } catch (Exception e) {
            log.error("发布缓存失效消息失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取当前节点ID
     */
    public String getNodeId() {
        return NODE_ID;
    }
}
