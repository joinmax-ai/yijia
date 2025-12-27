package com.yijia.shopping.service.h5;

import com.yijia.shopping.entity.h5.Member;
import com.yijia.shopping.entity.mongo.ChatMessageDoc;
import com.yijia.shopping.entity.mongo.ChatSessionDoc;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 客服聊天服务
 * 
 * @author YiJia
 * @date 2025-12-25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final MongoTemplate mongoTemplate;
    private final MemberService memberService;

    // 发送者类型
    public static final int SENDER_USER = 1;
    public static final int SENDER_STAFF = 2;
    public static final int SENDER_SYSTEM = 3;

    // 消息类型
    public static final int MSG_TEXT = 1;
    public static final int MSG_IMAGE = 2;
    public static final int MSG_PRODUCT = 3;
    public static final int MSG_ORDER = 4;

    // 会话状态
    public static final int SESSION_WAITING = 1;
    public static final int SESSION_ACTIVE = 2;
    public static final int SESSION_CLOSED = 3;

    /**
     * 创建或获取聊天会话
     */
    public ChatSessionDoc getOrCreateSession(Long memberId, String memberNickname, String memberAvatar) {
        // 查找用户现有的活跃会话
        Query query = new Query(Criteria.where("memberId").is(memberId)
                .and("status").in(SESSION_WAITING, SESSION_ACTIVE));

        ChatSessionDoc session = mongoTemplate.findOne(query, ChatSessionDoc.class);

        if (session != null) {
            return session;
        }

        // 获取会员信息（手机号）
        Member member = memberService.getById(memberId);
        String phone = member != null ? member.getPhone() : null;

        // 创建新会话
        session = new ChatSessionDoc();
        session.setSessionId(UUID.randomUUID().toString().replace("-", ""));
        session.setMemberId(memberId);
        session.setMemberNickname(memberNickname);
        session.setMemberAvatar(memberAvatar);
        session.setMemberPhone(phone);
        session.setStatus(SESSION_WAITING);
        session.setUnreadCount(0);
        session.setCreateTime(LocalDateTime.now());

        mongoTemplate.save(session);

        // 发送系统欢迎消息
        sendSystemMessage(session.getSessionId(), "您好！欢迎咨商城客服，请问有什么可以帮您？");

        log.info("创建聊天会话: sessionId={}, memberId={}", session.getSessionId(), memberId);
        return session;
    }

    /**
     * 发送消息
     */
    public ChatMessageDoc sendMessage(String sessionId, Integer senderType, Long senderId,
            String senderName, String senderAvatar,
            Integer messageType, String content, String extraData) {
        ChatMessageDoc message = new ChatMessageDoc();
        message.setSessionId(sessionId);
        message.setSenderType(senderType);
        message.setSenderId(senderId);
        message.setSenderName(senderName);
        message.setSenderAvatar(senderAvatar);
        message.setMessageType(messageType);
        message.setContent(content);
        message.setExtraData(extraData);
        message.setIsRead(false);
        message.setCreateTime(LocalDateTime.now());

        mongoTemplate.save(message);

        // 更新会话最后消息
        Query query = new Query(Criteria.where("sessionId").is(sessionId));
        Update update = new Update()
                .set("lastMessage", content)
                .set("lastMessageTime", LocalDateTime.now());

        // 如果是用户发送，增加客服端未读数
        if (senderType == SENDER_USER) {
            update.inc("unreadCount", 1);
        }

        mongoTemplate.updateFirst(query, update, ChatSessionDoc.class);

        log.debug("发送消息: sessionId={}, type={}", sessionId, messageType);

        // 推送WebSocket消息
        try {
            java.util.Map<String, Object> wsMsg = new java.util.HashMap<>();
            wsMsg.put("type", "message");
            wsMsg.put("data", message);
            com.yijia.shopping.common.websocket.ChatWebSocket.sendToSession(
                    sessionId,
                    com.alibaba.fastjson2.JSON.toJSONString(wsMsg));
        } catch (Exception e) {
            log.error("WebSocket推送失败: {}", e.getMessage());
        }

        return message;
    }

    /**
     * 发送系统消息
     */
    public ChatMessageDoc sendSystemMessage(String sessionId, String content) {
        return sendMessage(sessionId, SENDER_SYSTEM, 0L, "系统", null, MSG_TEXT, content, null);
    }

    /**
     * 获取会话消息列表
     */
    public List<ChatMessageDoc> getMessages(String sessionId, int limit) {
        Query query = new Query(Criteria.where("sessionId").is(sessionId))
                .with(Sort.by(Sort.Direction.DESC, "createTime"))
                .limit(limit);

        List<ChatMessageDoc> messages = mongoTemplate.find(query, ChatMessageDoc.class);
        // 按时间正序返回
        messages.sort((a, b) -> a.getCreateTime().compareTo(b.getCreateTime()));
        return messages;
    }

    /**
     * 获取更早的消息（用于加载更多）
     */
    public List<ChatMessageDoc> getMessagesBefore(String sessionId, LocalDateTime beforeTime, int limit) {
        Query query = new Query(Criteria.where("sessionId").is(sessionId)
                .and("createTime").lt(beforeTime))
                .with(Sort.by(Sort.Direction.DESC, "createTime"))
                .limit(limit);

        List<ChatMessageDoc> messages = mongoTemplate.find(query, ChatMessageDoc.class);
        messages.sort((a, b) -> a.getCreateTime().compareTo(b.getCreateTime()));
        return messages;
    }

    /**
     * 标记消息已读
     */
    public void markAsRead(String sessionId, Integer senderType) {
        // 标记所有对方发的消息为已读
        Query query = new Query(Criteria.where("sessionId").is(sessionId)
                .and("senderType").ne(senderType)
                .and("isRead").is(false));

        Update update = new Update().set("isRead", true);
        mongoTemplate.updateMulti(query, update, ChatMessageDoc.class);

        // 如果是客服标记已读，清零未读数
        if (senderType == SENDER_STAFF) {
            Query sessionQuery = new Query(Criteria.where("sessionId").is(sessionId));
            Update sessionUpdate = new Update().set("unreadCount", 0);
            mongoTemplate.updateFirst(sessionQuery, sessionUpdate, ChatSessionDoc.class);
        }
    }

    /**
     * 客服接入会话
     */
    public void assignStaff(String sessionId, Long staffId, String staffNickname) {
        Query query = new Query(Criteria.where("sessionId").is(sessionId));
        Update update = new Update()
                .set("staffId", staffId)
                .set("staffNickname", staffNickname)
                .set("status", SESSION_ACTIVE);

        mongoTemplate.updateFirst(query, update, ChatSessionDoc.class);

        // 发送系统消息
        sendSystemMessage(sessionId, "客服 " + staffNickname + " 为您服务");

        log.info("客服接入: sessionId={}, staffId={}", sessionId, staffId);
    }

    /**
     * 结束会话
     */
    public void closeSession(String sessionId) {
        Query query = new Query(Criteria.where("sessionId").is(sessionId));
        Update update = new Update()
                .set("status", SESSION_CLOSED)
                .set("endTime", LocalDateTime.now());

        mongoTemplate.updateFirst(query, update, ChatSessionDoc.class);

        sendSystemMessage(sessionId, "会话已结束，感谢您的咨询！");

        log.info("会话结束: sessionId={}", sessionId);
    }

    /**
     * 获取历史会话列表（已结束）
     */
    public List<ChatSessionDoc> getClosedSessions() {
        Query query = new Query(Criteria.where("status").is(SESSION_CLOSED));
        query.with(Sort.by(Sort.Direction.DESC, "lastMessageTime"));
        query.limit(100); // 限制100条
        return mongoTemplate.find(query, ChatSessionDoc.class);
    }

    /**
     * 获取等待接入的会话列表（客服端）
     */
    public List<ChatSessionDoc> getWaitingSessions() {
        Query query = new Query(Criteria.where("status").is(SESSION_WAITING))
                .with(Sort.by(Sort.Direction.ASC, "createTime"));

        return mongoTemplate.find(query, ChatSessionDoc.class);
    }

    /**
     * 获取客服的活跃会话列表
     */
    public List<ChatSessionDoc> getStaffSessions(Long staffId) {
        Query query = new Query(Criteria.where("staffId").is(staffId)
                .and("status").is(SESSION_ACTIVE))
                .with(Sort.by(Sort.Direction.DESC, "lastMessageTime"));

        return mongoTemplate.find(query, ChatSessionDoc.class);
    }

    /**
     * 获取用户的会话
     */
    public ChatSessionDoc getUserSession(Long memberId) {
        Query query = new Query(Criteria.where("memberId").is(memberId)
                .and("status").in(SESSION_WAITING, SESSION_ACTIVE));

        return mongoTemplate.findOne(query, ChatSessionDoc.class);
    }

    /**
     * 获取指定会话
     */
    public ChatSessionDoc getSession(String sessionId, Long memberId) {
        Query query = new Query(Criteria.where("sessionId").is(sessionId)
                .and("memberId").is(memberId));
        return mongoTemplate.findOne(query, ChatSessionDoc.class);
    }

    /**
     * 获取用户历史会话列表
     */
    public List<ChatSessionDoc> getHistorySessions(Long memberId) {
        Query query = new Query(Criteria.where("memberId").is(memberId))
                .with(Sort.by(Sort.Direction.DESC, "createTime"));
        return mongoTemplate.find(query, ChatSessionDoc.class);
    }

    /**
     * 定时检查会话超时（5分钟无消息自动结束）
     */
    @org.springframework.scheduling.annotation.Scheduled(cron = "0 0/1 * * * ?")
    public void checkSessionTimeout() {
        LocalDateTime timeoutTime = LocalDateTime.now().minusMinutes(5);

        // 查询最近5分钟无消息的活跃会话
        Query query = new Query(Criteria.where("status").in(SESSION_WAITING, SESSION_ACTIVE)
                .and("lastMessageTime").lt(timeoutTime));

        List<ChatSessionDoc> timeoutSessions = mongoTemplate.find(query, ChatSessionDoc.class);

        for (ChatSessionDoc session : timeoutSessions) {
            log.info("会话超时自动结束: sessionId={}", session.getSessionId());
            closeSession(session.getSessionId());
        }
    }
}

