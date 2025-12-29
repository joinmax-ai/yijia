package com.yijia.shopping.controller.h5;

import com.yijia.shopping.common.security.StpMemberUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.service.TwoLevelCacheService;
import com.yijia.shopping.dao.h5.AdvertisementDao;
import com.yijia.shopping.dao.h5.CategoryDao;
import com.yijia.shopping.dao.h5.ProductDao;
import com.yijia.shopping.entity.h5.mysql.Advertisement;
import com.yijia.shopping.entity.h5.mysql.Category;
import com.yijia.shopping.entity.h5.mysql.Product;
import com.yijia.shopping.service.h5.mongo.ProductRecommendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 首页控制器
 * 使用二级缓存（L1 Caffeine本地缓存 + L2 Redis分布式缓存）
 */
@RestController
@RequestMapping("/h5/home")
@RequiredArgsConstructor
@Tag(name = "H5-首页", description = "首页相关接口")
public class HomeController {

    private final CategoryDao categoryDao;
    private final ProductDao productDao;
    private final AdvertisementDao advertisementDao;
    private final TwoLevelCacheService cacheService;
    private final ProductRecommendService recommendService;

    // 缓存key
    private static final String CACHE_HOME_BANNERS = "home:banners";
    private static final String CACHE_HOME_CATEGORIES = "home:categories";
    private static final String CACHE_HOME_HOT_PRODUCTS = "home:hot_products";
    private static final String CACHE_HOME_NEW_PRODUCTS = "home:new_products";
    private static final String CACHE_HOME_RECOMMEND = "home:recommend_products";

    // 缓存过期时间（秒
    private static final long CACHE_EXPIRE = 600; // 10分钟

    @GetMapping("/index")
    @Operation(summary = "首页数据")
    public Result<Map<String, Object>> index() {
        Map<String, Object> result = new HashMap<>();

        // 轮播- 缓存10分钟
        List<Advertisement> banners = cacheService.get(CACHE_HOME_BANNERS, List.class, () -> {
            LocalDateTime now = LocalDateTime.now();
            return advertisementDao.selectList(
                    new LambdaQueryWrapper<Advertisement>()
                            .eq(Advertisement::getPosition, "home_banner")
                            .eq(Advertisement::getStatus, 1)
                            .and(w -> w
                                    .isNull(Advertisement::getStartTime)
                                    .or()
                                    .le(Advertisement::getStartTime, now))
                            .and(w -> w
                                    .isNull(Advertisement::getEndTime)
                                    .or()
                                    .ge(Advertisement::getEndTime, now))
                            .orderByAsc(Advertisement::getSort));
        }, CACHE_EXPIRE);
        result.put("banners", banners);

        // 分类导航(顶级分类) - 缓存10分钟
        List<Category> categories = cacheService.get(CACHE_HOME_CATEGORIES, List.class, () -> {
            return categoryDao.selectList(
                    new LambdaQueryWrapper<Category>()
                            .and(w -> w.isNull(Category::getParentCode)
                                    .or()
                                    .eq(Category::getParentCode, "")
                                    .or()
                                    .eq(Category::getParentCode, "0"))
                            .orderByAsc(Category::getLevel));
        }, CACHE_EXPIRE);
        result.put("categories", categories);

        // 热销商品 - 缓存10分钟
        List<Map<String, Object>> hotProducts = cacheService.get(CACHE_HOME_HOT_PRODUCTS, List.class, () -> {
            List<Product> products = productDao.selectList(
                    new LambdaQueryWrapper<Product>()
                            .eq(Product::getStatus, 1)
                            .orderByDesc(Product::getUpdateTime)
                            .last("LIMIT 8"));
            return convertProducts(products);
        }, CACHE_EXPIRE);
        result.put("hotProducts", hotProducts);

        // 新品推荐 - 使用推荐服务
        List<Product> newProductList = recommendService.getNewProducts(8);
        result.put("newProducts", convertProducts(newProductList));

        // 推荐商品 - 使用综合推荐算法
        Long memberId = null;
        try {
            if (StpMemberUtil.isLogin()) {
                memberId = StpMemberUtil.getLoginIdAsLong();
            }
        } catch (Exception ignored) {
        }

        List<Product> recommendList = recommendService.getHomeRecommend(memberId, 8);
        result.put("recommendProducts", convertProducts(recommendList));

        return Result.success(result);
    }

    @GetMapping("/search/suggest")
    @Operation(summary = "搜索建议")
    public Result<List<String>> searchSuggest(@RequestParam String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Result.success(Collections.emptyList());
        }

        // 搜索建议不做长时间缓存，使用短期缓存30
        String cacheKey = "search:suggest:" + keyword.toLowerCase();
        List<String> suggestions = cacheService.get(cacheKey, List.class, () -> {
            List<Product> products = productDao.selectList(
                    new LambdaQueryWrapper<Product>()
                            .like(Product::getName, keyword)
                            .eq(Product::getStatus, 1)
                            .select(Product::getName)
                            .last("LIMIT 10"));

            return products.stream()
                    .map(Product::getName)
                    .distinct()
                    .collect(Collectors.toList());
        }, 30);

        return Result.success(suggestions);
    }

    /**
     * 清除首页缓存在
     */
    public void clearHomeCache() {
        cacheService.delete(CACHE_HOME_BANNERS);
        cacheService.delete(CACHE_HOME_CATEGORIES);
        cacheService.delete(CACHE_HOME_HOT_PRODUCTS);
        cacheService.delete(CACHE_HOME_NEW_PRODUCTS);
        cacheService.delete(CACHE_HOME_RECOMMEND);
    }

    /**
     * 转换商品列表为前端所款格式
     */
    private List<Map<String, Object>> convertProducts(List<Product> products) {
        return products.stream().map(p -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", p.getId());
            item.put("sku", p.getSku());
            item.put("name", p.getName());
            item.put("price", p.getPrice());
            item.put("marketPrice", p.getMarketPrice());
            item.put("mainImage", p.getMainImage());
            return item;
        }).collect(Collectors.toList());
    }
}
