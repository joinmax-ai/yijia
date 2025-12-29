package com.yijia.shopping.dao.h5.mongo;

import com.yijia.shopping.entity.h5.mongo.ProductReviewDoc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 商品评论MongoDB Repository
 */
@Repository
public interface ProductReviewRepository extends MongoRepository<ProductReviewDoc, String> {

    Page<ProductReviewDoc> findByProductId(Long productId, Pageable pageable);

    List<ProductReviewDoc> findByMemberId(Long memberId);

    long countByProductId(Long productId);

    long countByProductIdAndRatingGreaterThanEqual(Long productId, Integer rating);
}
