package com.yijia.shopping.service.h5;

import com.yijia.shopping.dao.h5.mongo.UserBehaviorRepository;
import com.yijia.shopping.entity.h5.mongo.UserBehaviorDoc;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户行为分析服务 (MongoDB)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserBehaviorService {

    private final UserBehaviorRepository behaviorRepository;

    /**
     * 记录浏览行为
     */
    @Async
    public void recordView(Long memberId, Long productId, String deviceId, Integer duration) {
        UserBehaviorDoc behavior = new UserBehaviorDoc();
        behavior.setMemberId(memberId);
        behavior.setProductId(productId);
        behavior.setDeviceId(deviceId);
        behavior.setType("view");
        behavior.setDuration(duration);
        behavior.setCreateTime(LocalDateTime.now());
        behaviorRepository.save(behavior);
    }

    /**
     * 记录搜索行为
     */
    @Async
    public void recordSearch(Long memberId, String keyword, String deviceId) {
        UserBehaviorDoc behavior = new UserBehaviorDoc();
        behavior.setMemberId(memberId);
        behavior.setKeyword(keyword);
        behavior.setDeviceId(deviceId);
        behavior.setType("search");
        behavior.setCreateTime(LocalDateTime.now());
        behaviorRepository.save(behavior);
    }

    /**
     * 记录加购行为
     */
    @Async
    public void recordCart(Long memberId, Long productId) {
        UserBehaviorDoc behavior = new UserBehaviorDoc();
        behavior.setMemberId(memberId);
        behavior.setProductId(productId);
        behavior.setType("cart");
        behavior.setCreateTime(LocalDateTime.now());
        behaviorRepository.save(behavior);
    }

    /**
     * 记录收藏行为
     */
    @Async
    public void recordFavorite(Long memberId, Long productId) {
        UserBehaviorDoc behavior = new UserBehaviorDoc();
        behavior.setMemberId(memberId);
        behavior.setProductId(productId);
        behavior.setType("favorite");
        behavior.setCreateTime(LocalDateTime.now());
        behaviorRepository.save(behavior);
    }

    /**
     * 获取用户款近浏览的商品ID
     */
    public List<Long> getRecentViewedProducts(Long memberId, int limit) {
        List<UserBehaviorDoc> behaviors = behaviorRepository.findByMemberIdAndType(memberId, "view");
        return behaviors.stream()
                .filter(b -> b.getProductId() != null)
                .sorted((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()))
                .limit(limit)
                .map(UserBehaviorDoc::getProductId)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 获取用户搜索历史
     */
    public List<String> getSearchHistory(Long memberId, int limit) {
        List<UserBehaviorDoc> behaviors = behaviorRepository.findByMemberIdAndType(memberId, "search");
        return behaviors.stream()
                .filter(b -> b.getKeyword() != null)
                .sorted((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()))
                .limit(limit)
                .map(UserBehaviorDoc::getKeyword)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 获取热门商品（基于浏览量
     */
    public Map<Long, Long> getHotProducts(int days, int limit) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);
        // 款化实现现，实际应使用聚合查
        List<UserBehaviorDoc> behaviors = behaviorRepository.findAll();

        return behaviors.stream()
                .filter(b -> "view".equals(b.getType()))
                .filter(b -> b.getProductId() != null)
                .filter(b -> b.getCreateTime().isAfter(startTime))
                .collect(Collectors.groupingBy(UserBehaviorDoc::getProductId, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }

    /**
     * 获取热门搜索
     */
    public Map<String, Long> getHotKeywords(int days, int limit) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);
        List<UserBehaviorDoc> behaviors = behaviorRepository.findAll();

        return behaviors.stream()
                .filter(b -> "search".equals(b.getType()))
                .filter(b -> b.getKeyword() != null)
                .filter(b -> b.getCreateTime().isAfter(startTime))
                .collect(Collectors.groupingBy(UserBehaviorDoc::getKeyword, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }
}

