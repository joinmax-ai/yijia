package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.service.TwoLevelCacheService;
import com.yijia.shopping.dao.h5.ProductDao;
import com.yijia.shopping.entity.admin.Product;
import com.yijia.shopping.entity.mongo.SearchHistoryDoc;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 商品推荐服务
 * 支持多种推荐策略：浏览记录、购买记录、热门商品、同类商品
 * 
 * @author YiJia
 * @date 2025-12-25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductRecommendService {

    private final ProductDao productDao;
    private final MongoTemplate mongoTemplate;
    private final TwoLevelCacheService cacheService;

    // 缓存Key前缀
    private static final String CACHE_HOT_PRODUCTS = "recommend:hot";
    private static final long CACHE_TTL = 1800; // 30分钟

    /**
     * 获取首页推荐商品（综合推荐）
     * 结合热门商品和个性化推荐
     * 
     * @param memberId 会员ID（可为null）
     * @param limit    返回数量
     * @return 推荐商品列表
     */
    public List<Product> getHomeRecommend(Long memberId, int limit) {
        List<Product> result = new ArrayList<>();

        // 1. 如果已登录，获取个性化推荐（权重60%）
        if (memberId != null) {
            int personalCount = (int) (limit * 0.6);
            List<Product> personal = getPersonalRecommend(memberId, personalCount);
            result.addAll(personal);
        }

        // 2. 补充热门商品
        int hotCount = limit - result.size();
        if (hotCount > 0) {
            List<Product> hot = getHotProducts(hotCount + 10);
            // 去重后添加
            Set<Long> existIds = result.stream().map(Product::getId).collect(Collectors.toSet());
            for (Product p : hot) {
                if (!existIds.contains(p.getId()) && result.size() < limit) {
                    result.add(p);
                }
            }
        }

        return result;
    }

    /**
     * 获取个性化推荐（基于浏览记录）
     * 
     * @param memberId 会员ID
     * @param limit    返回数量
     * @return 推荐商品列表
     */
    public List<Product> getPersonalRecommend(Long memberId, int limit) {
        // 从MongoDB获取用户最近搜索的关键词和分类
        Query query = new Query(Criteria.where("memberId").is(memberId))
                .with(Sort.by(Sort.Direction.DESC, "createTime"))
                .limit(20);

        List<SearchHistoryDoc> histories = mongoTemplate.find(query, SearchHistoryDoc.class);

        if (histories.isEmpty()) {
            return Collections.emptyList();
        }

        // 提取搜索关键词
        Set<String> keywords = histories.stream()
                .map(SearchHistoryDoc::getKeyword)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (keywords.isEmpty()) {
            return Collections.emptyList();
        }

        // 基于关键词搜索相关商品
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);

        // 构建OR条件：名称包含任一关键词
        wrapper.and(w -> {
            boolean first = true;
            for (String keyword : keywords) {
                if (first) {
                    w.like(Product::getName, keyword);
                    first = false;
                } else {
                    w.or().like(Product::getName, keyword);
                }
            }
        });

        wrapper.orderByDesc(Product::getUpdateTime);
        wrapper.last("LIMIT " + limit);

        return productDao.selectList(wrapper);
    }

    /**
     * 获取热门商品（按销量/更新时间排序）
     * 带缓存
     * 
     * @param limit 返回数量
     * @return 热门商品列表
     */
    public List<Product> getHotProducts(int limit) {
        String cacheKey = CACHE_HOT_PRODUCTS + ":" + limit;
        String cached = cacheService.get(cacheKey);

        if (cached != null) {
            // 使用 TypeReference 正确反序列化泛型列表
            return com.alibaba.fastjson2.JSON.parseArray(cached, Product.class);
        }

        // 从数据库查询
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);
        wrapper.orderByDesc(Product::getUpdateTime);
        wrapper.last("LIMIT " + limit);
        List<Product> products = productDao.selectList(wrapper);

        // 存入缓存
        if (products != null && !products.isEmpty()) {
            cacheService.set(cacheKey, com.alibaba.fastjson2.JSON.toJSONString(products), CACHE_TTL);
        }

        return products;
    }

    /**
     * 获取同类商品推荐（相同分类）
     * 
     * @param productId 当前商品ID
     * @param limit     返回数量
     * @return 同类商品列表
     */
    public List<Product> getSimilarProducts(Long productId, int limit) {
        Product current = productDao.selectById(productId);
        if (current == null || current.getCategoryCode() == null) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);
        wrapper.eq(Product::getCategoryCode, current.getCategoryCode());
        wrapper.ne(Product::getId, productId); // 排除当前商品
        wrapper.orderByDesc(Product::getUpdateTime);
        wrapper.last("LIMIT " + limit);

        return productDao.selectList(wrapper);
    }

    /**
     * 获取品牌相关商品推荐
     * 
     * @param productId 当前商品ID
     * @param limit     返回数量
     * @return 同品牌商品列表
     */
    public List<Product> getBrandProducts(Long productId, int limit) {
        Product current = productDao.selectById(productId);
        if (current == null || current.getBrandId() == null) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);
        wrapper.eq(Product::getBrandId, current.getBrandId());
        wrapper.ne(Product::getId, productId);
        wrapper.orderByDesc(Product::getUpdateTime);
        wrapper.last("LIMIT " + limit);

        return productDao.selectList(wrapper);
    }

    /**
     * 获取新品推荐
     * 
     * @param limit 返回数量
     * @return 新品列表
     */
    public List<Product> getNewProducts(int limit) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);
        wrapper.orderByDesc(Product::getCreateTime);
        wrapper.last("LIMIT " + limit);

        return productDao.selectList(wrapper);
    }

    /**
     * 清除推荐缓存
     */
    public void clearRecommendCache() {
        cacheService.delete(CACHE_HOT_PRODUCTS + ":10");
        cacheService.delete(CACHE_HOT_PRODUCTS + ":20");
        log.info("推荐缓存已清除");
    }
}
