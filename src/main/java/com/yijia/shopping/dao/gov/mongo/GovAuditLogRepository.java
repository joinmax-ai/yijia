package com.yijia.shopping.dao.gov.mongo;

import com.yijia.shopping.entity.gov.mongo.GovAuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 政府审核日志Repository
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Repository
public interface GovAuditLogRepository extends MongoRepository<GovAuditLog, String> {
    
    List<GovAuditLog> findByBusinessTypeAndBusinessIdOrderByCreateTimeDesc(Integer businessType, Long businessId);
    
    List<GovAuditLog> findByAuditorIdOrderByCreateTimeDesc(Long auditorId);
}
