package com.yijia.shopping.common.scheduler;

import com.yijia.shopping.entity.mongo.ChatSessionDoc;
import com.yijia.shopping.service.h5.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 聊天会话超时调度器
 * 自动结束超时未活动的会话
 * 
 * @author YiJia
 * @date 2025-12-25
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatSessionScheduler {

    private final MongoTemplate mongoTemplate;
    private final ChatService chatService;

    /** 会话超时时间（分钟） - 30分钟无活动自动结束 */
    private static final int SESSION_TIMEOUT_MINUTES = 30;

    /**
     * 每5分钟检查一次超时会话
     */
    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void checkTimeoutSessions() {
        LocalDateTime timeoutThreshold = LocalDateTime.now().minusMinutes(SESSION_TIMEOUT_MINUTES);

        // 查询超时的活跃会话
        Query query = new Query(Criteria.where("status").in(ChatService.SESSION_WAITING, ChatService.SESSION_ACTIVE)
                .andOperator(
                        Criteria.where("lastMessageTime").lt(timeoutThreshold)
                                .orOperator(
                                        Criteria.where("lastMessageTime").exists(false),
                                        Criteria.where("lastMessageTime").is(null))));

        // 简化查询：查找最后消息时间超过阈值的会话
        Query simpleQuery = new Query(
                Criteria.where("status").in(ChatService.SESSION_WAITING, ChatService.SESSION_ACTIVE)
                        .and("lastMessageTime").lt(timeoutThreshold));

        List<ChatSessionDoc> timeoutSessions = mongoTemplate.find(simpleQuery, ChatSessionDoc.class);

        if (!timeoutSessions.isEmpty()) {
            log.info("发现{}个超时会话，开始自动结束", timeoutSessions.size());

            for (ChatSessionDoc session : timeoutSessions) {
                try {
                    chatService.closeSession(session.getSessionId());
                    log.info("自动结束超时会话: sessionId={}, memberId={}",
                            session.getSessionId(), session.getMemberId());
                } catch (Exception e) {
                    log.error("结束超时会话失败: sessionId={}, error={}",
                            session.getSessionId(), e.getMessage());
                }
            }
        }
    }

    /**
     * 每天凌晨2点清理过期会话数据（保留30天）
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupOldSessions() {
        LocalDateTime threshold = LocalDateTime.now().minusDays(30);

        // 删除30天前已结束的会话
        Query query = new Query(
                Criteria.where("status").is(ChatService.SESSION_CLOSED)
                        .and("endTime").lt(threshold));

        long deletedCount = mongoTemplate.remove(query, ChatSessionDoc.class).getDeletedCount();

        if (deletedCount > 0) {
            log.info("清理过期会话数据: {}条", deletedCount);
        }
    }
}
