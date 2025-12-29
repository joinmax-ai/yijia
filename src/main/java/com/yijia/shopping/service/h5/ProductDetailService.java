package com.yijia.shopping.service.h5;

import com.yijia.shopping.dao.h5.mongo.ProductDetailRepository;
import com.yijia.shopping.dao.h5.mongo.ProductReviewRepository;
import com.yijia.shopping.entity.common.mongo.ProductDetailDoc;
import com.yijia.shopping.entity.h5.mongo.ProductReviewDoc;
import com.yijia.shopping.common.model.MongoPage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 商品详情服务 (MongoDB)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductDetailService {

    private final ProductDetailRepository detailRepository;
    private final ProductReviewRepository reviewRepository;

    /**
     * 获取商品详情
     */
    public ProductDetailDoc getDetail(Long productId) {
        return detailRepository.findByProductId(productId).orElse(null);
    }

    /**
     * 保存商品详情
     */
    public ProductDetailDoc saveDetail(ProductDetailDoc detail) {
        // 检查是否已存在
        Optional<ProductDetailDoc> existing = detailRepository.findByProductId(detail.getProductId());
        if (existing.isPresent()) {
            detail.setId(existing.get().getId());
        }
        detail.setUpdateTime(LocalDateTime.now());
        return detailRepository.save(detail);
    }

    /**
     * 删除商品详情
     */
    public void deleteDetail(Long productId) {
        detailRepository.deleteByProductId(productId);
    }

    /**
     * 获取商品评论列表
     */
    /**
     * 获取商品评论列表
     */
    public MongoPage<ProductReviewDoc> getReviews(Long productId, int pageNo, int pageSize) {
        PageRequest pageRequest = PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<ProductReviewDoc> page = reviewRepository.findByProductId(productId, pageRequest);
        return new MongoPage<>(page.getContent(), page.getPageable(), page.getTotalElements());
    }

    /**
     * 添加评论
     */
    public ProductReviewDoc addReview(ProductReviewDoc review) {
        review.setCreateTime(LocalDateTime.now());
        review.setLikeCount(0);
        return reviewRepository.save(review);
    }

    /**
     * 获取评论统计
     */
    public Map<String, Object> getReviewStats(Long productId) {
        long total = reviewRepository.countByProductId(productId);
        long good = reviewRepository.countByProductIdAndRatingGreaterThanEqual(productId, 4);

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("goodCount", good);
        stats.put("goodRate", total > 0 ? (double) good / total * 100 : 0);
        return stats;
    }

    /**
     * 商家回复评论
     */
    public void replyReview(String reviewId, String reply) {
        reviewRepository.findById(reviewId).ifPresent(review -> {
            review.setReply(reply);
            review.setReplyTime(LocalDateTime.now());
            reviewRepository.save(review);
        });
    }

    /**
     * 点赞评论
     */
    public void likeReview(String reviewId) {
        reviewRepository.findById(reviewId).ifPresent(review -> {
            review.setLikeCount(review.getLikeCount() + 1);
            reviewRepository.save(review);
        });
    }
}