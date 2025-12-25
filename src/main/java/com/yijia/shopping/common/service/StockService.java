package com.yijia.shopping.common.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * 库存服务
 * 使用Redis实现现库存预扣减，防止超卖
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StockService {

    private final StringRedisTemplate redisTemplate;
    private final DistributedLockService lockService;

    private static final String STOCK_PREFIX = "product_stock:";

    // Lua脚本：原子扣减库存，如果库存不足返回-1
    private static final String DEDUCT_STOCK_SCRIPT = "local stock = redis.call('get', KEYS[1]) " +
            "if stock == false then " +
            "    return -2 " + // 库存不存在
            "end " +
            "if tonumber(stock) < tonumber(ARGV[1]) then " +
            "    return -1 " + // 库存不足
            "end " +
            "return redis.call('decrby', KEYS[1], ARGV[1])";

    // Lua脚本：原子增加库存
    private static final String INCREASE_STOCK_SCRIPT = "local stock = redis.call('get', KEYS[1]) " +
            "if stock == false then " +
            "    redis.call('set', KEYS[1], ARGV[1]) " +
            "    return tonumber(ARGV[1]) " +
            "end " +
            "return redis.call('incrby', KEYS[1], ARGV[1])";

    /**
     * 初始化商品库存到Redis
     * 
     * @param sku   商品SKU
     * @param stock 库存数量
     */
    public void initStock(String sku, int stock) {
        String key = STOCK_PREFIX + sku;
        redisTemplate.opsForValue().set(key, String.valueOf(stock));
        log.info("初始化库 sku: {}, stock: {}", sku, stock);
    }

    /**
     * 获取商品库存在
     * 
     * @param sku 商品SKU
     * @return 库存数量，不存在返回null
     */
    public Integer getStock(String sku) {
        String key = STOCK_PREFIX + sku;
        String stock = redisTemplate.opsForValue().get(key);
        return stock != null ? Integer.parseInt(stock) : null;
    }

    /**
     * 扣减库存
     * 
     * @param sku      商品SKU
     * @param quantity 扣减数量
     * @return [错误信息, 扣减后库存] - 错误信息为null表示成功
     */
    public Object[] deductStock(String sku, int quantity) {
        String key = STOCK_PREFIX + sku;
        DefaultRedisScript<Long> script = new DefaultRedisScript<>(DEDUCT_STOCK_SCRIPT, Long.class);
        Long result = redisTemplate.execute(script, Collections.singletonList(key), String.valueOf(quantity));

        if (result == null || result == -2) {
            log.warn("扣减库存失败: 库存不存在 sku: {}", sku);
            return new Object[] { "库存不存在", null };
        }

        if (result == -1) {
            log.warn("扣减库存失败: 库存不足, sku: {}, quantity: {}", sku, quantity);
            return new Object[] { "库存不足", null };
        }

        log.info("扣减库存成功, sku: {}, quantity: {}, remaining: {}", sku, quantity, result);
        return new Object[] { null, result.intValue() };
    }

    /**
     * 增加库存（用于订单取消等场景
     * 
     * @param sku      商品SKU
     * @param quantity 增加数量
     * @return 增加后的库存在
     */
    public int increaseStock(String sku, int quantity) {
        String key = STOCK_PREFIX + sku;
        DefaultRedisScript<Long> script = new DefaultRedisScript<>(INCREASE_STOCK_SCRIPT, Long.class);
        Long result = redisTemplate.execute(script, Collections.singletonList(key), String.valueOf(quantity));

        log.info("增加库存成功, sku: {}, quantity: {}, total: {}", sku, quantity, result);
        return result != null ? result.intValue() : quantity;
    }

    /**
     * 批量扣减库存（带事务回滚）
     * 如果任一商品库存不足，则全部回滚
     * 
     * @return 错误信息，null表示成功
     */
    public String deductStockBatch(java.util.Map<String, Integer> skuQuantityMap) {
        java.util.Map<String, Integer> deducted = new java.util.HashMap<>();

        for (java.util.Map.Entry<String, Integer> entry : skuQuantityMap.entrySet()) {
            String sku = entry.getKey();
            Integer quantity = entry.getValue();
            Object[] result = deductStock(sku, quantity);
            String error = (String) result[0];
            if (error != null) {
                // 回滚已扣减的库存
                for (java.util.Map.Entry<String, Integer> deductedEntry : deducted.entrySet()) {
                    try {
                        increaseStock(deductedEntry.getKey(), deductedEntry.getValue());
                    } catch (Exception ex) {
                        log.error("回滚库存失败, sku: {}, quantity: {}", deductedEntry.getKey(), deductedEntry.getValue(),
                                ex);
                    }
                }
                return error;
            }
            deducted.put(sku, quantity);
        }
        return null;
    }
}
