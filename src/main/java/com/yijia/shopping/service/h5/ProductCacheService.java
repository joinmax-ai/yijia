package com.yijia.shopping.service.h5;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.service.CacheService;
import com.yijia.shopping.dao.h5.CategoryDao;
import com.yijia.shopping.dao.h5.ProductDao;
import com.yijia.shopping.entity.h5.mysql.Category;
import com.yijia.shopping.entity.h5.mysql.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品缓存服务
 * 缓存常用的商品数据，避免频繁查询数据库
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductCacheService {

    private final ProductDao productDao;
    private final CategoryDao categoryDao;
    private final CacheService cacheService;

    /**
     * 获取商品详情（带缓存）
     */
    public Product getProductBySku(String sku) {
        String key = CacheService.Keys.productDetail(sku);

        String cached = cacheService.getOrLoad(key, CacheService.TTL.THIRTY_MINUTES, () -> {
            Product product = productDao.selectOne(
                    new LambdaQueryWrapper<Product>()
                            .eq(Product::getSku, sku));
            return product != null ? JSON.toJSONString(product) : null;
        });

        return cached != null ? JSON.parseObject(cached, Product.class) : null;
    }

    /**
     * 获取热门商品（带缓存）
     */
    public List<Product> getHotProducts(int limit) {
        String key = CacheService.Keys.hotProducts();

        String cached = cacheService.getOrLoad(key, CacheService.TTL.TEN_MINUTES, () -> {
            List<Product> products = productDao.selectList(
                    new LambdaQueryWrapper<Product>()
                            .eq(Product::getStatus, 1)
                            .orderByDesc(Product::getUpdateTime)
                            .last("LIMIT " + limit));
            return JSON.toJSONString(products);
        });

        return cached != null ? JSON.parseArray(cached, Product.class) : List.of();
    }

    /**
     * 获取分类列表（带缓存）
     */
    public List<Category> getCategoryList() {
        String key = CacheService.Keys.categoryList();

        String cached = cacheService.getOrLoad(key, CacheService.TTL.ONE_HOUR, () -> {
            List<Category> categories = categoryDao.selectList(
                    new LambdaQueryWrapper<Category>()
                            .orderByAsc(Category::getCode));
            return JSON.toJSONString(categories);
        });

        return cached != null ? JSON.parseArray(cached, Category.class) : List.of();
    }

    /**
     * 获取一级分类（带缓存）
     */
    public List<Category> getTopCategories() {
        String key = "category:top";

        String cached = cacheService.getOrLoad(key, CacheService.TTL.ONE_HOUR, () -> {
            List<Category> categories = categoryDao.selectList(
                    new LambdaQueryWrapper<Category>()
                            .isNull(Category::getParentCode)
                            .orderByAsc(Category::getCode));
            return JSON.toJSONString(categories);
        });

        return cached != null ? JSON.parseArray(cached, Category.class) : List.of();
    }

    /**
     * 清除商品缓存
     */
    public void clearProductCache(String sku) {
        cacheService.delete(CacheService.Keys.productDetail(sku));
        // 同时清除热门商品缓存
        cacheService.delete(CacheService.Keys.hotProducts());
        log.info("清除商品缓存: sku={}", sku);
    }

    /**
     * 清除分类缓存
     */
    public void clearCategoryCache() {
        cacheService.deleteByPattern("category:*");
        log.info("清除分类缓存");
    }

    /**
     * 清除首页缓存
     */
    public void clearHomeCache() {
        cacheService.delete(CacheService.Keys.homeData());
        cacheService.delete(CacheService.Keys.homeBanners());
        cacheService.delete(CacheService.Keys.hotProducts());
        log.info("清除首页缓存");
    }

    /**
     * 预热缓存（启动时调用）
     */
    public void warmUpCache() {
        log.info("开始预热缓存...");
        try {
            // 预热分类
            getCategoryList();
            getTopCategories();
            // 预热热门商品
            getHotProducts(20);
            log.info("缓存预热完成");
        } catch (Exception e) {
            log.error("缓存预热失败", e);
        }
    }
}

