package com.yijia.shopping.dao.app.mongo;

import com.yijia.shopping.entity.app.mongo.AppPushToken;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * App推送Token Repository
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Repository
public interface AppPushTokenRepository extends MongoRepository<AppPushToken, String> {
    
    Optional<AppPushToken> findByDeviceId(String deviceId);
    
    Optional<AppPushToken> findByMemberId(Long memberId);
}
