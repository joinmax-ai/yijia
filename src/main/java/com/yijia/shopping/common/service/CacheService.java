package com.yijia.shopping.common.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 缓存服务
 * 提供统一的缓存管理，包含防缓存雪崩缓存穿透策
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheService {

    private final StringRedisTemplate redisTemplate;
    private final DistributedLockService lockService;

    private static final Random RANDOM = new Random();

    // 空标记（用于防止缓存穿）
    private static final String NULL_VALUE = "NULL_PLACEHOLDER";
    // 空缓存时间（秒）
    private static final long NULL_VALUE_TTL = 60;

    /**
     * 获取缓存（带穿保护）
     * 如果缓存不存在，则执行loader加载数据并缓
     * 
     * @param key        缓存key
     * @param ttlSeconds 缓存时间（秒
     * @param loader     数据加载
     * @return 缓存的，如果数据不存在返回null
     */
    public String getOrLoad(String key, long ttlSeconds, Supplier<String> loader) {
        // 1. 先查缓存在
        String cached = redisTemplate.opsForValue().get(key);

        // 2. 如果是空值标记，说明数据不存在（防止穿）
        if (NULL_VALUE.equals(cached)) {
            return null;
        }

        // 3. 缓存命中
        if (cached != null) {
            return cached;
        }

        // 4. 缓存未命中，使用分布式锁防止缓存击穿
        String lockKey = "cache_lock:" + key;
        return lockService.executeWithLock(lockKey, () -> {
            // 双重款
            String doubleCheck = redisTemplate.opsForValue().get(key);
            if (doubleCheck != null) {
                return NULL_VALUE.equals(doubleCheck) ? null : doubleCheck;
            }

            // 加载数据
            String value = loader.get();

            if (value != null) {
                // 数据存在，使用随机过期时间防止雪
                long actualTtl = addRandomOffset(ttlSeconds);
                redisTemplate.opsForValue().set(key, value, actualTtl, TimeUnit.SECONDS);
            } else {
                // 数据不存在，缓存空防止穿
                redisTemplate.opsForValue().set(key, NULL_VALUE, NULL_VALUE_TTL, TimeUnit.SECONDS);
            }

            return value;
        });
    }

    /**
     * 设置缓存（带雪崩保护
     * 自动添加随机过期时间偏移
     */
    public void set(String key, String value, long ttlSeconds) {
        if (value == null) {
            // 缓存空防止穿
            redisTemplate.opsForValue().set(key, NULL_VALUE, NULL_VALUE_TTL, TimeUnit.SECONDS);
        } else {
            long actualTtl = addRandomOffset(ttlSeconds);
            redisTemplate.opsForValue().set(key, value, actualTtl, TimeUnit.SECONDS);
        }
    }

    /**
     * 直接设置缓存（固定过期时间）
     */
    public void setFixed(String key, String value, long ttlSeconds) {
        redisTemplate.opsForValue().set(key, value, ttlSeconds, TimeUnit.SECONDS);
    }

    /**
     * 获取缓存在
     */
    public String get(String key) {
        String value = redisTemplate.opsForValue().get(key);
        if (NULL_VALUE.equals(value)) {
            return null;
        }
        return value;
    }

    /**
     * 删除缓存在
     */
    public void delete(String key) {
        redisTemplate.delete(key);
    }

    /**
     * 批量删除缓存在
     */
    public void deleteByPattern(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    /**
     * 判断key是否存在
     */
    public boolean hasKey(String key) {
        Boolean exists = redisTemplate.hasKey(key);
        return exists != null && exists;
    }

    /**
     * 刷新过期时间隔
     */
    public void expire(String key, long ttlSeconds) {
        redisTemplate.expire(key, ttlSeconds, TimeUnit.SECONDS);
    }

    /**
     * 添加随机过期时间偏移（防止缓存雪崩）
     * 在基款TTL上增-20%的随机偏
     */
    private long addRandomOffset(long baseTtl) {
        // 添加0-20%的随机偏
        int offset = RANDOM.nextInt((int) (baseTtl * 0.2) + 1);
        return baseTtl + offset;
    }

    // ========== 常用缓存Key定义 ==========

    public static class Keys {
        /** 商品详情缓存 */
        public static String productDetail(String sku) {
            return "product:detail:" + sku;
        }

        /** 商品列表缓存 */
        public static String productList(String categoryCode, int pageNo) {
            return "product:list:" + categoryCode + ":" + pageNo;
        }

        /** 分类列表缓存 */
        public static String categoryList() {
            return "category:list";
        }

        /** 分类树缓*/
        public static String categoryTree() {
            return "category:tree";
        }

        /** 品牌列表缓存 */
        public static String brandList() {
            return "brand:list";
        }

        /** 首页数据缓存 */
        public static String homeData() {
            return "home:data";
        }

        /** 首页Banner缓存 */
        public static String homeBanners() {
            return "home:banners";
        }

        /** 热门商品缓存 */
        public static String hotProducts() {
            return "product:hot";
        }

        /** 系统配置缓存 */
        public static String sysConfig(String key) {
            return "sys:config:" + key;
        }

        /** 字典缓存 */
        public static String dict(String type) {
            return "sys:dict:" + type;
        }
    }

    // ========== 常用TTL定义（秒=========

    public static class TTL {
        /** 1分钟 */
        public static final long ONE_MINUTE = 60;
        /** 5分钟 */
        public static final long FIVE_MINUTES = 300;
        /** 10分钟 */
        public static final long TEN_MINUTES = 600;
        /** 30分钟 */
        public static final long THIRTY_MINUTES = 1800;
        /** 1小时 */
        public static final long ONE_HOUR = 3600;
        /** 2小时 */
        public static final long TWO_HOURS = 7200;
        /** 12小时 */
        public static final long TWELVE_HOURS = 43200;
        /** 1*/
        public static final long ONE_DAY = 86400;
        /** 7*/
        public static final long ONE_WEEK = 604800;
    }
}
