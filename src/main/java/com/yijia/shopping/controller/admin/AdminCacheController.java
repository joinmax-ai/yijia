package com.yijia.shopping.controller.admin;

import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.service.SystemCacheService;
import com.yijia.shopping.controller.h5.HomeController;
import com.yijia.shopping.service.h5.HotSearchService;
import com.yijia.shopping.service.h5.MemberLevelService;
import com.yijia.shopping.service.h5.ProductCacheService;
import com.yijia.shopping.service.h5.ProductRecommendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 缓存管理控制器
 */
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

    @GetMapping("/list")
    @Operation(summary = "获取缓存类型列表")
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

    private Map<String, Object> createCacheItem(String key, String name, String description) {
        Map<String, Object> item = new HashMap<>();
        item.put("key", key);
        item.put("name", name);
        item.put("description", description);
        return item;
    }
}
