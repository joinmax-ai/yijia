package com.yijia.shopping.dao.app.mongo;

import com.yijia.shopping.entity.app.mongo.AppDeviceInfo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * App设备信息Repository
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Repository
public interface AppDeviceInfoRepository extends MongoRepository<AppDeviceInfo, String> {
    
    Optional<AppDeviceInfo> findByDeviceId(String deviceId);
    
    Optional<AppDeviceInfo> findByMemberId(Long memberId);
}
