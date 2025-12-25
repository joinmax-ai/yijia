package com.yijia.shopping.common.websocket;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.yijia.shopping.entity.mongo.ChatMessageDoc;
import com.yijia.shopping.service.h5.ChatService;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 聊天WebSocket端点
 * 
 * @author YiJia
 * @date 2025-12-25
 */
@Slf4j
@Component
@ServerEndpoint("/ws/chat/{sessionId}")
public class ChatWebSocket {

    private static ChatService chatService;

    @Autowired
    public void setChatService(ChatService chatService) {
        ChatWebSocket.chatService = chatService;
    }

    /** 所有连接的会话 */
    private static final Map<String, Map<String, Session>> sessionMap = new ConcurrentHashMap<>();

    /** 当前会话 */
    private Session wsSession;
    private String sessionId;
    private String clientId;
    private Integer userType; // 1用户 2客服
    private Long userId;
    private String userName;
    private String userAvatar;

    /**
     * 连接建立
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("sessionId") String sessionId) {
        this.wsSession = session;
        this.sessionId = sessionId;
        this.clientId = session.getId();

        // 从查询参数获取用户信息
        Map<String, java.util.List<String>> params = session.getRequestParameterMap();
        this.userType = getIntParam(params, "userType", 1);
        this.userId = getLongParam(params, "userId", 0L);
        this.userName = getStringParam(params, "userName", "访客");
        this.userAvatar = getStringParam(params, "userAvatar", "");

        // 加入会话房间
        sessionMap.computeIfAbsent(sessionId, k -> new ConcurrentHashMap<>()).put(clientId, session);

        log.info("WebSocket连接建立: sessionId={}, clientId={}, userName={}", sessionId, clientId, userName);

        // 发送连接成功消息
        sendToClient(session, createSystemMessage("连接成功"));
    }

    /**
     * 收到消息
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        log.debug("收到消息: sessionId={}, message={}", sessionId, message);

        try {
            JSONObject json = JSON.parseObject(message);
            String type = json.getString("type");
            String content = json.getString("content");
            String extraData = json.getString("extraData");
            Integer messageType = json.getIntValue("messageType", ChatService.MSG_TEXT);

            if ("message".equals(type)) {
                // 保存消息到MongoDB
                ChatMessageDoc msg = chatService.sendMessage(
                        sessionId,
                        userType,
                        userId,
                        userName,
                        userAvatar,
                        messageType,
                        content,
                        extraData);

                // 广播给会话中的所有人
                broadcastToSession(JSON.toJSONString(Map.of(
                        "type", "message",
                        "data", msg)));
            } else if ("read".equals(type)) {
                // 标记已读
                chatService.markAsRead(sessionId, userType);
            }
        } catch (Exception e) {
            log.error("处理消息失败: {}", e.getMessage());
            sendToClient(session, createErrorMessage("消息处理失败"));
        }
    }

    /**
     * 连接关闭
     */
    @OnClose
    public void onClose() {
        Map<String, Session> room = sessionMap.get(sessionId);
        if (room != null) {
            room.remove(clientId);
            if (room.isEmpty()) {
                sessionMap.remove(sessionId);
            }
        }
        log.info("WebSocket连接关闭: sessionId={}, clientId={}", sessionId, clientId);
    }

    /**
     * 连接错误
     */
    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket错误: sessionId={}, error={}", sessionId, error.getMessage());
    }

    /**
     * 广播消息给会话中的所有人
     */
    private void broadcastToSession(String message) {
        Map<String, Session> room = sessionMap.get(sessionId);
        if (room != null) {
            room.values().forEach(session -> sendToClient(session, message));
        }
    }

    /**
     * 发送消息给指定客户端
     */
    private void sendToClient(Session session, String message) {
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                log.error("发送WebSocket消息失败: {}", e.getMessage());
            }
        }
    }

    private String createSystemMessage(String content) {
        return JSON.toJSONString(Map.of(
                "type", "system",
                "content", content));
    }

    private String createErrorMessage(String content) {
        return JSON.toJSONString(Map.of(
                "type", "error",
                "content", content));
    }

    // 辅助方法
    private Integer getIntParam(Map<String, java.util.List<String>> params, String key, Integer defaultValue) {
        java.util.List<String> values = params.get(key);
        if (values != null && !values.isEmpty()) {
            try {
                return Integer.parseInt(values.get(0));
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    private Long getLongParam(Map<String, java.util.List<String>> params, String key, Long defaultValue) {
        java.util.List<String> values = params.get(key);
        if (values != null && !values.isEmpty()) {
            try {
                return Long.parseLong(values.get(0));
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    private String getStringParam(Map<String, java.util.List<String>> params, String key, String defaultValue) {
        java.util.List<String> values = params.get(key);
        if (values != null && !values.isEmpty()) {
            return values.get(0);
        }
        return defaultValue;
    }

    /**
     * 向指定会话发送消息（供外部调用）
     */
    public static void sendToSession(String sessionId, String message) {
        Map<String, Session> room = sessionMap.get(sessionId);
        if (room != null) {
            room.values().forEach(session -> {
                if (session.isOpen()) {
                    try {
                        session.getBasicRemote().sendText(message);
                    } catch (IOException e) {
                        log.error("发送消息失败: {}", e.getMessage());
                    }
                }
            });
        }
    }
}
