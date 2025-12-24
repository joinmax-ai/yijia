package com.yijia.shopping.service.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.service.TwoLevelCacheService;
import com.yijia.shopping.dao.h5.ProductDao;
import com.yijia.shopping.entity.admin.Product;
import com.yijia.shopping.entity.mongo.HotKeywordDoc;
import com.yijia.shopping.entity.mongo.SearchHistoryDoc;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 热搜服务
 * 使用MongoDB存储搜索记录，Redis缓存热搜词
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HotSearchService {

    private final MongoTemplate mongoTemplate;
    private final ProductDao productDao;
    private final TwoLevelCacheService cacheService;

    // Redis缓存Key
    private static final String CACHE_HOT_KEYWORDS = "search:hot_keywords";
    private static final String CACHE_PRODUCT_COUNT = "search:product_count";

    // 缓存过期时间（秒）
    private static final long CACHE_EXPIRE = 300; // 5分钟

    /**
     * 记录搜索行为（写入MongoDB，异步更新热搜词统计）
     */
    public void recordSearch(String keyword, Long memberId, String ipAddress, Integer resultCount) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return;
        }

        String normalizedKeyword = keyword.trim().toLowerCase();

        // 1. 保存搜索记录到MongoDB
        SearchHistoryDoc history = new SearchHistoryDoc();
        history.setKeyword(normalizedKeyword);
        history.setMemberId(memberId);
        history.setIpAddress(ipAddress);
        history.setResultCount(resultCount);
        history.setCreateTime(LocalDateTime.now());

        mongoTemplate.save(history);
        log.debug("记录搜索: keyword={}, memberId={}, resultCount={}", keyword, memberId, resultCount);

        // 2. 更新热搜词统计（upsert）
        updateHotKeywordStats(normalizedKeyword);

        // 3. 清除缓存，下次查询时刷新
        cacheService.delete(CACHE_HOT_KEYWORDS);
    }

    /**
     * 更新热搜词统计
     */
    private void updateHotKeywordStats(String keyword) {
        Query query = new Query(Criteria.where("keyword").is(keyword));
        Update update = new Update()
                .inc("searchCount", 1)
                .set("lastSearchTime", LocalDateTime.now())
                .set("updateTime", LocalDateTime.now())
                .setOnInsert("keyword", keyword);

        mongoTemplate.upsert(query, update, HotKeywordDoc.class);
    }

    /**
     * 获取热搜词列表（优先从Redis缓存获取）
     * 
     * @param limit 返回数量
     * @return 热搜词列表
     */
    @SuppressWarnings("unchecked")
    public List<String> getHotKeywords(int limit) {
        // 优先查询缓存
        List<String> cached = cacheService.get(CACHE_HOT_KEYWORDS, List.class, () -> {
            // 缓存未命中，从MongoDB查询
            return fetchHotKeywordsFromDB(limit);
        }, CACHE_EXPIRE);

        return cached != null ? cached : Collections.emptyList();
    }

    /**
     * 从MongoDB获取热搜词
     */
    private List<String> fetchHotKeywordsFromDB(int limit) {
        Query query = new Query()
                .with(Sort.by(Sort.Direction.DESC, "searchCount"))
                .limit(limit);

        List<HotKeywordDoc> docs = mongoTemplate.find(query, HotKeywordDoc.class);
        return docs.stream()
                .map(HotKeywordDoc::getKeyword)
                .collect(Collectors.toList());
    }

    /**
     * 获取热搜词及搜索次数
     * 
     * @param limit 返回数量
     * @return 热搜词及次数
     */
    public List<Map<String, Object>> getHotKeywordsWithCount(int limit) {
        Query query = new Query()
                .with(Sort.by(Sort.Direction.DESC, "searchCount"))
                .limit(limit);

        List<HotKeywordDoc> docs = mongoTemplate.find(query, HotKeywordDoc.class);
        return docs.stream()
                .map(doc -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("keyword", doc.getKeyword());
                    item.put("searchCount", doc.getSearchCount());
                    return item;
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取商品总数（带缓存）
     */
    public long getProductCount() {
        Long count = cacheService.get(CACHE_PRODUCT_COUNT, Long.class, () -> {
            return productDao.selectCount(
                    new LambdaQueryWrapper<Product>()
                            .eq(Product::getStatus, 1));
        }, CACHE_EXPIRE);

        return count != null ? count : 0;
    }

    /**
     * 刷新热搜缓存（手动调用或定时任务）
     */
    public void refreshHotKeywordsCache() {
        cacheService.delete(CACHE_HOT_KEYWORDS);
        getHotKeywords(10); // 预热缓存
        log.info("热搜词缓存已刷新");
    }
}
