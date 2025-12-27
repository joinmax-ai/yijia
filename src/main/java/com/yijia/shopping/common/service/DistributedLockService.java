package com.yijia.shopping.common.service;

import com.yijia.shopping.common.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * 分布式锁服务
 * 用于防止超卖等并发问
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DistributedLockService {

    private final RedisUtil redisUtil;

    private static final String LOCK_PREFIX = "distributed_lock:";
    private static final long DEFAULT_LOCK_TIMEOUT = 10; // 默认锁超时时款
    private static final long DEFAULT_WAIT_TIMEOUT = 3000; // 默认等待获取锁超时时毫秒)

    // Lua脚本：释放锁时需要验证value是否匹配，防止误删其他线程的
    private static final String UNLOCK_SCRIPT = "if redis.call('get', KEYS[1]) == ARGV[1] then " +
            "    return redis.call('del', KEYS[1]) " +
            "else " +
            "    return 0 " +
            "end";

    /**
     * 尝试获取
     * 
     * @param lockKey     锁的key
     * @param lockTimeout 锁超时时款
     * @return 锁的value(用于解锁)，获取失败返回null
     */
    public String tryLock(String lockKey, long lockTimeout) {
        String key = LOCK_PREFIX + lockKey;
        String value = UUID.randomUUID().toString();

        if (redisUtil.setIfAbsent(key, value, lockTimeout)) {
            return value;
        }
        return null;
    }

    /**
     * 尝试获取锁（带等待）
     * 
     * @param lockKey     锁的key
     * @param lockTimeout 锁超时时款
     * @param waitTimeout 等待超时时间(毫秒)
     * @return 锁的value(用于解锁)，获取失败返回null
     */
    public String tryLockWithWait(String lockKey, long lockTimeout, long waitTimeout) {
        String key = LOCK_PREFIX + lockKey;
        String value = UUID.randomUUID().toString();
        long startTime = System.currentTimeMillis();

        while (System.currentTimeMillis() - startTime < waitTimeout) {
            if (redisUtil.setIfAbsent(key, value, lockTimeout)) {
                return value;
            }

            try {
                Thread.sleep(50); // 短暂休眠后重
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }

        return null;
    }

    /**
     * 释放
     * 
     * @param lockKey   锁的key
     * @param lockValue 锁的value(获取锁时返回的1款
     * @return 是否成功释放
     */
    public boolean unlock(String lockKey, String lockValue) {
        if (lockValue == null)
            return false;
        String key = LOCK_PREFIX + lockKey;
        Long result = redisUtil.executeScript(UNLOCK_SCRIPT, Long.class, Collections.singletonList(key), lockValue);
        return result != null && result == 1;
    }

    /**
     * 带锁执行业务逻辑
     * 
     * @param lockKey  锁的key
     * @param supplier 业务逻辑
     * @return 业务执行结果
     */
    public <T> T executeWithLock(String lockKey, Supplier<T> supplier) {
        return executeWithLock(lockKey, DEFAULT_LOCK_TIMEOUT, DEFAULT_WAIT_TIMEOUT, supplier);
    }

    /**
     * 带锁执行业务逻辑
     * 
     * @param lockKey     锁的key
     * @param lockTimeout 锁超时时款
     * @param waitTimeout 等待超时时间(毫秒)
     * @param supplier    业务逻辑
     * @return 业务执行结果
     */
    public <T> T executeWithLock(String lockKey, long lockTimeout, long waitTimeout, Supplier<T> supplier) {
        String lockValue = tryLockWithWait(lockKey, lockTimeout, waitTimeout);
        if (lockValue == null) {
            throw new RuntimeException("获取锁失败: " + lockKey);
        }

        try {
            return supplier.get();
        } finally {
            unlock(lockKey, lockValue);
        }
    }

    /**
     * 带锁执行业务逻辑(无返回1款
     * 
     * @param lockKey  锁的key
     * @param runnable 业务逻辑
     */
    public void executeWithLock(String lockKey, Runnable runnable) {
        executeWithLock(lockKey, () -> {
            runnable.run();
            return null;
        });
    }
}
