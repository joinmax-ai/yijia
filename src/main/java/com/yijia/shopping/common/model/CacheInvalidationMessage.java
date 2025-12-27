package com.yijia.shopping.common.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 缓存失效消息
 * 用于通过 Redis Pub/Sub 广播缓存失效事件到所有节点
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CacheInvalidationMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 缓存名称
     * 使用 "*" 表示清除所有缓存
     */
    private String cacheName;

    /**
     * 缓存 Key 模式
     * 可选，用于按模式清除特定的缓存项
     */
    private String keyPattern;

    /**
     * 是否全量清除
     * true: 清除整个缓存
     * false: 按 keyPattern 清除
     */
    private boolean clearAll;

    /**
     * 消息来源节点标识
     * 用于避免重复处理自己发送的消息（可选）
     */
    private String sourceNodeId;

    /**
     * 创建全量清除消息
     */
    public static CacheInvalidationMessage clearAll(String cacheName) {
        return new CacheInvalidationMessage(cacheName, null, true, null);
    }

    /**
     * 创建按模式清除消息
     */
    public static CacheInvalidationMessage clearByPattern(String cacheName, String keyPattern) {
        return new CacheInvalidationMessage(cacheName, keyPattern, false, null);
    }
}
