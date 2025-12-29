package com.yijia.shopping.controller.h5;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.service.MessageService;
import com.yijia.shopping.entity.h5.mysql.Message;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * H5消息控制器
 */
@RestController
@RequestMapping("/h5/message")
@RequiredArgsConstructor
@Tag(name = "H5-消息", description = "消息通知相关接口")
public class MessageController {

    private final MessageService messageService;

    @GetMapping("/list")
    @Operation(summary = "消息列表")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        Page<Message> page = messageService.getUserMessages(memberId, type, pageNo, pageSize);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        return Result.success(result);
    }

    @GetMapping("/unread")
    @Operation(summary = "未读消息")
    public Result<Map<String, Object>> unreadCount() {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        Map<String, Object> data = new HashMap<>();
        data.put("count", messageService.getUnreadCount(memberId));
        return Result.success(data);
    }

    @PostMapping("/read/{id}")
    @Operation(summary = "标记为已")
    public Result<Void> markAsRead(@PathVariable Long id) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        messageService.markAsRead(memberId, id);
        return Result.success(null);
    }

    @PostMapping("/readAll")
    @Operation(summary = "全部标记为已")
    public Result<Void> markAllAsRead() {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        messageService.markAllAsRead(memberId);
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除消息")
    public Result<Void> delete(@PathVariable Long id) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        messageService.deleteMessage(memberId, id);
        return Result.success(null);
    }
}
