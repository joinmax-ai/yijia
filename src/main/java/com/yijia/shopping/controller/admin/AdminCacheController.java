package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.stats.CacheStats;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.service.CacheInvalidationPublisher;
import com.yijia.shopping.common.service.SystemCacheService;
import com.yijia.shopping.common.util.RedisUtil;
import com.yijia.shopping.controller.h5.HomeController;
import com.yijia.shopping.service.h5.mongo.HotSearchService;
import com.yijia.shopping.service.h5.MemberLevelService;
import com.yijia.shopping.service.h5.ProductCacheService;
import com.yijia.shopping.service.h5.mongo.ProductRecommendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 缓存管理控制器
 * 提供缓存查看、清理和统计功能，支持集群广播
 */
@Slf4j
@RestController
@RequestMapping("/admin/cache")
@RequiredArgsConstructor
@Tag(name = "后台-缓存管理", description = "缓存刷新和管理")
public class AdminCacheController {

    private final HomeController homeController;
    private final ProductCacheService productCacheService;
    private final ProductRecommendService recommendService;
    private final MemberLevelService memberLevelService;
    private final HotSearchService hotSearchService;
    private final SystemCacheService systemCacheService;
    private final CacheManager caffeineCacheManager;
    private final CacheInvalidationPublisher cacheInvalidationPublisher;
    private final RedisUtil redisUtil;

    @GetMapping("/list")
    @Operation(summary = "获取缓存类型列表")
    @SaCheckPermission(value = "system:cache:list", type = "admin")
    public Result<List<Map<String, Object>>> list() {
        List<Map<String, Object>> caches = new ArrayList<>();

        caches.add(createCacheItem("home", "首页缓存", "轮播图、分类、热门商品、新品推荐"));
        caches.add(createCacheItem("product", "商品缓存", "商品详情、商品列表"));
        caches.add(createCacheItem("recommend", "推荐缓存", "热门商品、个性化推荐"));
        caches.add(createCacheItem("category", "分类缓存", "分类树、分类列表"));
        caches.add(createCacheItem("member_level", "会员等级缓存", "会员等级列表"));
        caches.add(createCacheItem("hot_search", "热搜缓存", "热门搜索关键词"));
        caches.add(createCacheItem("system", "系统配置缓存", "系统配置参数"));
        caches.add(createCacheItem("all", "全部缓存", "清除所有缓存"));

        return Result.success(caches);
    }

    @PostMapping("/refresh/{type}")
    @Operation(summary = "刷新指定类型缓存")
    @SaCheckPermission(value = "system:cache:clear", type = "admin")
    @Log(title = "缓存管理", type = LogType.UPDATE)
    public Result<String> refresh(@PathVariable String type) {
        switch (type) {
            case "home":
                homeController.clearHomeCache();
                // 预热：调用index方法重新加载缓存
                homeController.index();
                break;
            case "product":
                productCacheService.clearHomeCache();
                break;
            case "recommend":
                recommendService.clearRecommendCache();
                break;
            case "category":
                systemCacheService.clearCategoryCache();
                productCacheService.clearCategoryCache();
                break;
            case "member_level":
                memberLevelService.clearCache();
                break;
            case "hot_search":
                hotSearchService.refreshHotKeywordsCache();
                break;
            case "system":
                systemCacheService.refreshAllCache();
                break;
            case "all":
                homeController.clearHomeCache();
                productCacheService.clearHomeCache();
                productCacheService.clearCategoryCache();
                recommendService.clearRecommendCache();
                memberLevelService.clearCache();
                hotSearchService.refreshHotKeywordsCache();
                systemCacheService.clearCategoryCache();
                systemCacheService.refreshAllCache();
                // 预热首页缓存
                homeController.index();
                break;
            default:
                return Result.error("Unknown cache type: " + type);
        }
        return Result.success("缓存已刷新");
    }

    /**
     * 获取 Caffeine 缓存统计信息
     */
    @GetMapping("/stats")
    @Operation(summary = "获取缓存统计信息")
    @SaCheckPermission(value = "system:cache:list", type = "admin")
    public Result<List<Map<String, Object>>> getCacheStats() {
        List<Map<String, Object>> statsList = new ArrayList<>();

        for (String cacheName : caffeineCacheManager.getCacheNames()) {
            org.springframework.cache.Cache springCache = caffeineCacheManager.getCache(cacheName);
            if (springCache instanceof CaffeineCache) {
                CaffeineCache caffeineCache = (CaffeineCache) springCache;
                Cache<Object, Object> nativeCache = caffeineCache.getNativeCache();
                CacheStats stats = nativeCache.stats();

                Map<String, Object> cacheInfo = new LinkedHashMap<>();
                cacheInfo.put("name", cacheName);
                cacheInfo.put("size", nativeCache.estimatedSize());
                cacheInfo.put("hitCount", stats.hitCount());
                cacheInfo.put("missCount", stats.missCount());
                cacheInfo.put("hitRate", String.format("%.2f%%", stats.hitRate() * 100));
                cacheInfo.put("evictionCount", stats.evictionCount());
                cacheInfo.put("loadSuccessCount", stats.loadSuccessCount());
                cacheInfo.put("loadFailureCount", stats.loadFailureCount());
                cacheInfo.put("averageLoadPenalty", String.format("%.2f ms", stats.averageLoadPenalty() / 1_000_000.0));

                statsList.add(cacheInfo);
            }
        }

        return Result.success(statsList);
    }

    /**
     * 清除所有缓存（广播到所有节点）
     */
    @PostMapping("/clear/all")
    @Operation(summary = "清除所有缓存（集群广播）")
    @SaCheckPermission(value = "system:cache:clear", type = "admin")
    @Log(title = "缓存管理", type = LogType.DELETE)
    public Result<String> clearAllCache() {
        // 广播清除所有节点的 Caffeine 缓存
        cacheInvalidationPublisher.publishClearAll("*");

        // 清除 Redis 业务缓存
        long deletedCount = redisUtil.deletePattern("cache:*");

        // 同时执行本地业务缓存清理
        homeController.clearHomeCache();
        productCacheService.clearHomeCache();
        productCacheService.clearCategoryCache();
        recommendService.clearRecommendCache();
        memberLevelService.clearCache();
        systemCacheService.clearCategoryCache();
        systemCacheService.refreshAllCache();

        log.info("全量缓存清理完成，Redis 删除 {} 个 key", deletedCount);
        return Result.success("所有缓存已清除（已广播到集群所有节点）");
    }

    /**
     * 按名称清除 Caffeine 缓存（广播到所有节点）
     */
    @PostMapping("/caffeine/clear/{cacheName}")
    @Operation(summary = "清除指定Caffeine缓存（集群广播）")
    @SaCheckPermission(value = "system:cache:clear", type = "admin")
    @Log(title = "缓存管理", type = LogType.DELETE)
    public Result<String> clearCaffeineCacheByName(@PathVariable String cacheName) {
        // 广播清除指定缓存到所有节点
        cacheInvalidationPublisher.publishClearAll(cacheName);

        log.info("Caffeine缓存 [{}] 已清除（已广播）", cacheName);
        return Result.success("缓存 [" + cacheName + "] 已清除（已广播到集群所有节点）");
    }

    /**
     * 获取 Redis 缓存 Key 列表
     */
    @GetMapping("/redis/keys")
    @Operation(summary = "获取Redis缓存Key列表")
    @SaCheckPermission(value = "system:cache:list", type = "admin")
    public Result<Set<String>> getRedisKeys(@RequestParam(defaultValue = "cache:*") String pattern) {
        Set<String> keys = redisUtil.keys(pattern);
        return Result.success(keys);
    }

    /**
     * 清除 Redis 业务缓存
     */
    @PostMapping("/redis/clear")
    @Operation(summary = "清除Redis缓存")
    @SaCheckPermission(value = "system:cache:clear", type = "admin")
    @Log(title = "Redis缓存清理", type = LogType.DELETE)
    public Result<String> clearRedisCache(@RequestParam(defaultValue = "cache:*") String pattern) {
        long deletedCount = redisUtil.deletePattern(pattern);
        log.info("Redis 缓存清理完成，删除 {} 个 key，pattern={}", deletedCount, pattern);
        return Result.success("已删除 " + deletedCount + " 个 Redis 缓存项");
    }

    /**
     * 获取当前节点ID（用于集群识别）
     */
    @GetMapping("/node")
    @Operation(summary = "获取当前节点ID")
    @SaCheckPermission(value = "system:cache:list", type = "admin")
    public Result<String> getCurrentNodeId() {
        return Result.success(cacheInvalidationPublisher.getNodeId());
    }

    /**
     * 获取 Caffeine 缓存名称列表
     */
    @GetMapping("/caffeine/names")
    @Operation(summary = "获取Caffeine缓存名称列表")
    @SaCheckPermission(value = "system:cache:list", type = "admin")
    public Result<Collection<String>> getCaffeineCacheNames() {
        Collection<String> cacheNames = caffeineCacheManager.getCacheNames();
        return Result.success(cacheNames);
    }

    private Map<String, Object> createCacheItem(String key, String name, String description) {
        Map<String, Object> item = new HashMap<>();
        item.put("key", key);
        item.put("name", name);
        item.put("description", description);
        return item;
    }
}
