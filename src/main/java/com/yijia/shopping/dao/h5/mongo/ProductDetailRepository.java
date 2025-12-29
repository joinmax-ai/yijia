package com.yijia.shopping.dao.h5.mongo;

import com.yijia.shopping.entity.common.mongo.ProductDetailDoc;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 商品详情MongoDB Repository
 */
@Repository
public interface ProductDetailRepository extends MongoRepository<ProductDetailDoc, String> {

    Optional<ProductDetailDoc> findByProductId(Long productId);

    void deleteByProductId(Long productId);
}
