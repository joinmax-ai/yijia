package com.yijia.shopping.controller.h5;

import com.yijia.shopping.common.security.StpMemberUtil;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.h5.mongo.ChatMessageDoc;
import com.yijia.shopping.entity.h5.mongo.ChatSessionDoc;
import com.yijia.shopping.service.h5.mongo.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * H5客服聊天接口
 * 
 * @author YiJia
 * @date 2025-12-25
 */
@Tag(name = "H5客服聊天")
@RestController
@RequestMapping("/h5/chat")
@RequiredArgsConstructor
public class H5ChatController {

    private final ChatService chatService;

    @Operation(summary = "获取或创建聊天会话")
    @PostMapping("/session")
    @Log(title = "创建聊天会话", type = LogType.CREATE)
    public Result<ChatSessionDoc> getOrCreateSession(@RequestBody Map<String, String> params) {
        Long memberId = StpMemberUtil.getLoginIdAsLong();
        String nickname = params.getOrDefault("nickname", "用户" + memberId);
        String avatar = params.getOrDefault("avatar", "");

        ChatSessionDoc session = chatService.getOrCreateSession(memberId, nickname, avatar);
        return Result.success(session);
    }

    @Operation(summary = "获取历史会话列表")
    @GetMapping("/history")
    public Result<List<ChatSessionDoc>> getHistory() {
        Long memberId = StpMemberUtil.getLoginIdAsLong();
        List<ChatSessionDoc> list = chatService.getHistorySessions(memberId);
        return Result.success(list);
    }

    @Operation(summary = "获取会话详情")
    @GetMapping("/session")
    public Result<ChatSessionDoc> getSession(@RequestParam(required = false) String sessionId) {
        Long memberId = StpMemberUtil.getLoginIdAsLong();
        if (sessionId != null) {
            ChatSessionDoc session = chatService.getSession(sessionId, memberId);
            return Result.success(session);
        }
        ChatSessionDoc session = chatService.getUserSession(memberId);
        return Result.success(session);
    }

    @Operation(summary = "发送消息")
    @PostMapping("/message")
    public Result<ChatMessageDoc> sendMessage(@RequestBody Map<String, Object> params) {
        Long memberId = StpMemberUtil.getLoginIdAsLong();
        String sessionId = (String) params.get("sessionId");
        String content = (String) params.get("content");
        Integer messageType = (Integer) params.getOrDefault("messageType", ChatService.MSG_TEXT);
        String extraData = (String) params.get("extraData");
        String nickname = (String) params.getOrDefault("nickname", "用户" + memberId);
        String avatar = (String) params.getOrDefault("avatar", "");

        ChatMessageDoc message = chatService.sendMessage(
                sessionId, ChatService.SENDER_USER, memberId,
                nickname, avatar, messageType, content, extraData);

        return Result.success(message);
    }

    @Operation(summary = "获取消息列表")
    @GetMapping("/messages")
    public Result<List<ChatMessageDoc>> getMessages(
            @RequestParam String sessionId,
            @RequestParam(defaultValue = "50") int limit) {
        List<ChatMessageDoc> messages = chatService.getMessages(sessionId, limit);
        return Result.success(messages);
    }

    @Operation(summary = "获取更早的消息")
    @GetMapping("/messages/before")
    public Result<List<ChatMessageDoc>> getMessagesBefore(
            @RequestParam String sessionId,
            @RequestParam String beforeTime,
            @RequestParam(defaultValue = "20") int limit) {
        LocalDateTime time = LocalDateTime.parse(beforeTime);
        List<ChatMessageDoc> messages = chatService.getMessagesBefore(sessionId, time, limit);
        return Result.success(messages);
    }

    @Operation(summary = "标记消息已读")
    @PostMapping("/read")
    public Result<Void> markAsRead(@RequestBody Map<String, String> params) {
        String sessionId = params.get("sessionId");
        chatService.markAsRead(sessionId, ChatService.SENDER_USER);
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
