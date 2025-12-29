package com.yijia.shopping.controller.admin;

import com.yijia.shopping.common.security.StpAdminUtil;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.h5.mongo.ChatMessageDoc;
import com.yijia.shopping.entity.h5.mongo.ChatSessionDoc;
import com.yijia.shopping.service.h5.mongo.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Admin客服管理接口
 * 
 * @author YiJia
 * @date 2025-12-25
 */
@Tag(name = "Admin客服管理")
@RestController
@RequestMapping("/admin/chat")
@RequiredArgsConstructor
public class AdminChatController {

    private final ChatService chatService;

    @Operation(summary = "获取等待接入的会话列表")
    @GetMapping("/waiting")
    public Result<List<ChatSessionDoc>> getWaitingSessions() {
        List<ChatSessionDoc> sessions = chatService.getWaitingSessions();
        return Result.success(sessions);
    }

    @Operation(summary = "获取当前客服的会话列表")
    @GetMapping("/my")
    public Result<List<ChatSessionDoc>> getMySessions() {
        Long staffId = StpAdminUtil.getLoginIdAsLong();
        List<ChatSessionDoc> sessions = chatService.getStaffSessions(staffId);
        return Result.success(sessions);
    }

    @Operation(summary = "获取历史会话列表")
    @GetMapping("/history")
    public Result<List<ChatSessionDoc>> getHistorySessions() {
        List<ChatSessionDoc> sessions = chatService.getClosedSessions();
        return Result.success(sessions);
    }

    @Operation(summary = "接入会话")
    @PostMapping("/assign")
    public Result<Void> assignSession(@RequestBody Map<String, String> params) {
        String sessionId = params.get("sessionId");
        Long staffId = StpAdminUtil.getLoginIdAsLong();
        String staffName = (String) StpAdminUtil.stpLogic.getSession().get("nickname");
        if (staffName == null) {
            staffName = "客服" + staffId;
        }

        chatService.assignStaff(sessionId, staffId, staffName);
        return Result.success(null);
    }

    @Operation(summary = "发送消息")
    @PostMapping("/message")
    public Result<ChatMessageDoc> sendMessage(@RequestBody Map<String, Object> params) {
        Long staffId = StpAdminUtil.getLoginIdAsLong();
        String staffName = (String) StpAdminUtil.stpLogic.getSession().get("nickname");
        if (staffName == null) {
            staffName = "客服" + staffId;
        }

        String sessionId = (String) params.get("sessionId");
        String content = (String) params.get("content");
        Integer messageType = (Integer) params.getOrDefault("messageType", ChatService.MSG_TEXT);
        String extraData = (String) params.get("extraData");
        String avatar = (String) params.getOrDefault("avatar", "");

        ChatMessageDoc message = chatService.sendMessage(
                sessionId, ChatService.SENDER_STAFF, staffId,
                staffName, avatar, messageType, content, extraData);

        return Result.success(message);
    }

    @Operation(summary = "获取会话消息列表")
    @GetMapping("/messages")
    public Result<List<ChatMessageDoc>> getMessages(
            @RequestParam String sessionId,
            @RequestParam(defaultValue = "50") int limit) {
        List<ChatMessageDoc> messages = chatService.getMessages(sessionId, limit);
        return Result.success(messages);
    }

    @Operation(summary = "标记消息已读")
    @PostMapping("/read")
    public Result<Void> markAsRead(@RequestBody Map<String, String> params) {
        String sessionId = params.get("sessionId");
        chatService.markAsRead(sessionId, ChatService.SENDER_STAFF);
        return Result.success(null);
    }

    @Operation(summary = "结束会话")
    @PostMapping("/close")
    public Result<Void> closeSession(@RequestBody Map<String, String> params) {
        String sessionId = params.get("sessionId");
        chatService.closeSession(sessionId);
        return Result.success(null);
    }
}
