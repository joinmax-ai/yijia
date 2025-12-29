package com.yijia.shopping.dao.h5.mongo;

import com.yijia.shopping.entity.h5.mongo.UserBehaviorDoc;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户行为MongoDB Repository
 */
@Repository
public interface UserBehaviorRepository extends MongoRepository<UserBehaviorDoc, String> {

    List<UserBehaviorDoc> findByMemberId(Long memberId);

    List<UserBehaviorDoc> findByMemberIdAndType(Long memberId, String type);

    List<UserBehaviorDoc> findByMemberIdAndCreateTimeGreaterThan(Long memberId, LocalDateTime startTime);

    long countByProductIdAndType(Long productId, String type);

    long countByKeywordAndType(String keyword, String type);
}
