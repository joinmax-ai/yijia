package com.yijia.shopping.common.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 二级缓存服务
 * L1: Caffeine本地缓存（高速，容量有限制
 * L2: Redis分布式缓存（稍慢，容量大，支持集群）
 * 
 * 读取顺序: L1 -> L2 -> 数据
 * 写入顺序: 数据-> L2 -> L1
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TwoLevelCacheService {

    private final StringRedisTemplate redisTemplate;
    private final DistributedLockService lockService;

    // 空值标记
    private static final String NULL_VALUE = "NULL_PLACEHOLDER";

    // 随机过期时间比例（防雪崩）
    private static final double RANDOM_TTL_RATIO = 0.1; // ±10%
    private final Random random = new Random();

    // 不同TTL的本地缓
    private Cache<String, String> shortCache; // 1分钟
    private Cache<String, String> defaultCache; // 5分钟
    private Cache<String, String> longCache; // 30分钟

    // 缓存名称映射
    private final Map<String, Cache<String, String>> cacheMap = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        shortCache = Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(1, TimeUnit.MINUTES)
                .recordStats()
                .build();

        defaultCache = Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .recordStats()
                .build();

        longCache = Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(30, TimeUnit.MINUTES)
                .recordStats()
                .build();

        cacheMap.put("short", shortCache);
        cacheMap.put("default", defaultCache);
        cacheMap.put("long", longCache);

        log.info("二级缓存服务初始化完成");
    }

    /**
     * 获取或加载数据（使用默认缓存在
     */
    public String getOrLoad(String key, long redisTtlSeconds, Supplier<String> loader) {
        return getOrLoad(key, redisTtlSeconds, "default", loader);
    }

    /**
     * 获取或加载数
     * 
     * @param key             缓存key
     * @param redisTtlSeconds Redis缓存时间（秒
     * @param cacheType       本地缓存类型：short(1分钟), default(5分钟), long(30分钟)
     * @param loader          数据加载
     * @return 缓存的1款
     */
    public String getOrLoad(String key, long redisTtlSeconds, String cacheType, Supplier<String> loader) {
        Cache<String, String> localCache = cacheMap.getOrDefault(cacheType, defaultCache);

        // 1. 先查本地缓存 (L1)
        String localValue = localCache.getIfPresent(key);
        if (localValue != null) {
            if (NULL_VALUE.equals(localValue)) {
                return null;
            }
            log.debug("L1缓存命中: {}", key);
            return localValue;
        }

        // 2. 再查Redis缓存 (L2)
        String redisValue = redisTemplate.opsForValue().get(key);
        if (redisValue != null) {
            if (NULL_VALUE.equals(redisValue)) {
                // 回填本地缓存在
                localCache.put(key, NULL_VALUE);
                return null;
            }
            log.debug("L2缓存命中: {}", key);
            // 回填本地缓存在
            localCache.put(key, redisValue);
            return redisValue;
        }

        // 3. 双缓存都没命中，使用分布式锁加载数据
        String lockKey = "cache_lock:" + key;
        return lockService.executeWithLock(lockKey, () -> {
            // 双重款
            String doubleCheck = localCache.getIfPresent(key);
            if (doubleCheck != null) {
                return NULL_VALUE.equals(doubleCheck) ? null : doubleCheck;
            }

            // 加载数据
            String value = loader.get();

            if (value != null) {
                // 写入Redis (L2) - 使用随机过期时间防雪崩
                long randomTtl = randomizeTtl(redisTtlSeconds);
                redisTemplate.opsForValue().set(key, value, randomTtl, TimeUnit.SECONDS);
                // 写入本地缓存 (L1)
                localCache.put(key, value);
                log.debug("数据加载并缓 {}", key);
            } else {
                // 缓存空防止穿
                redisTemplate.opsForValue().set(key, NULL_VALUE, 60, TimeUnit.SECONDS);
                localCache.put(key, NULL_VALUE);
                log.debug("缓存空1款 {}", key);
            }

            return value;
        });
    }

    /**
     * 设置缓存在
     */
    public void set(String key, String value, long redisTtlSeconds) {
        set(key, value, redisTtlSeconds, "default");
    }

    /**
     * 设置缓存在
     */
    public void set(String key, String value, long redisTtlSeconds, String cacheType) {
        Cache<String, String> localCache = cacheMap.getOrDefault(cacheType, defaultCache);

        if (value == null) {
            redisTemplate.opsForValue().set(key, NULL_VALUE, 60, TimeUnit.SECONDS);
            localCache.put(key, NULL_VALUE);
        } else {
            redisTemplate.opsForValue().set(key, value, redisTtlSeconds, TimeUnit.SECONDS);
            localCache.put(key, value);
        }
    }

    /**
     * 获取缓存在
     */
    public String get(String key) {
        return get(key, "default");
    }

    /**
     * 获取缓存在
     */
    public String get(String key, String cacheType) {
        Cache<String, String> localCache = cacheMap.getOrDefault(cacheType, defaultCache);

        // 先查本地
        String localValue = localCache.getIfPresent(key);
        if (localValue != null) {
            return NULL_VALUE.equals(localValue) ? null : localValue;
        }

        // 再查Redis
        String redisValue = redisTemplate.opsForValue().get(key);
        if (redisValue != null) {
            localCache.put(key, redisValue);
            return NULL_VALUE.equals(redisValue) ? null : redisValue;
        }

        return null;
    }

    /**
     * 获取缓存，支持泛型（带loader
     * 
     * @param key        缓存key
     * @param clazz      返回类型
     * @param loader     数据加载
     * @param ttlSeconds 缓存时间（秒
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz, Supplier<T> loader, long ttlSeconds) {
        String value = getOrLoad(key, ttlSeconds, () -> {
            T data = loader.get();
            if (data == null) {
                return null;
            }
            return com.alibaba.fastjson2.JSON.toJSONString(data);
        });

        if (value == null) {
            return null;
        }

        return com.alibaba.fastjson2.JSON.parseObject(value, clazz);
    }

    /**
     * 删除缓存（两级都删除
     */
    public void delete(String key) {
        delete(key, "default");
    }

    /**
     * 删除缓存（两级都删除
     */
    public void delete(String key, String cacheType) {
        Cache<String, String> localCache = cacheMap.getOrDefault(cacheType, defaultCache);
        localCache.invalidate(key);
        redisTemplate.delete(key);
        log.debug("删除缓存: {}", key);
    }

    /**
     * 清空本地缓存在
     * 注意：仅清空本地缓存，不影响Redis
     */
    public void clearLocal() {
        shortCache.invalidateAll();
        defaultCache.invalidateAll();
        longCache.invalidateAll();
        log.info("本地缓存已清理");
    }

    /**
     * 清空指定类型的本地缓
     */
    public void clearLocal(String cacheType) {
        Cache<String, String> cache = cacheMap.get(cacheType);
        if (cache != null) {
            cache.invalidateAll();
            log.info("本地缓存[{}]已清理", cacheType);
        }
    }

    /**
     * 获取缓存统计信息
     */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new ConcurrentHashMap<>();

        cacheMap.forEach((name, cache) -> {
            var cacheStats = cache.stats();
            Map<String, Object> stat = new ConcurrentHashMap<>();
            stat.put("hitCount", cacheStats.hitCount());
            stat.put("missCount", cacheStats.missCount());
            stat.put("hitRate", String.format("%.2f%%", cacheStats.hitRate() * 100));
            stat.put("size", cache.estimatedSize());
            stats.put(name, stat);
        });

        return stats;
    }

    /**
     * 随机化过期时间（防止缓存雪崩）
     * 在基础TTL上增加±10%的随机浮动
     * 
     * @param baseTtlSeconds 基础过期时间（秒）
     * @return 随机化后的过期时间
     */
    private long randomizeTtl(long baseTtlSeconds) {
        if (baseTtlSeconds <= 0) {
            return baseTtlSeconds;
        }
        // 计算随机浮动范围 (±10%)
        long range = (long) (baseTtlSeconds * RANDOM_TTL_RATIO);
        if (range == 0) {
            return baseTtlSeconds;
        }
        // 生成 -range 到 +range 之间的随机值
        long offset = random.nextLong(range * 2 + 1) - range;
        return Math.max(1, baseTtlSeconds + offset);
    }

    // ================== Redis Set 操作（用于在线用户管理）==================

    /**
     * 添加元素Redis Set
     */
    public void addToSet(String key, String value) {
        redisTemplate.opsForSet().add(key, value);
        log.debug("添加到Set: {} -> {}", key, value);
    }

    /**
     * Redis Set 移除元素
     */
    public void removeFromSet(String key, String value) {
        redisTemplate.opsForSet().remove(key, value);
        log.debug("从Set移除: {} -> {}", key, value);
    }

    /**
     * 获取 Redis Set 款有成
     */
    public java.util.Set<String> getSetMembers(String key) {
        var members = redisTemplate.opsForSet().members(key);
        return members != null ? members : java.util.Collections.emptySet();
    }

    /**
     * 检查元素是否在 Redis Set
     */
    public boolean isSetMember(String key, String value) {
        Boolean result = redisTemplate.opsForSet().isMember(key, value);
        return result != null && result;
    }

    /**
     * 获取 Redis Set 大小
     */
    public long getSetSize(String key) {
        Long size = redisTemplate.opsForSet().size(key);
        return size != null ? size : 0;
    }
}
