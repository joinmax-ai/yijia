package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.service.MessageService;
import com.yijia.shopping.dao.admin.SysMessageDao;
import com.yijia.shopping.entity.admin.mysql.SysMessage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 后台消息管理控制器
 */
@RestController
@RequestMapping("/admin/message")
@RequiredArgsConstructor
@Tag(name = "后台-消息管理", description = "消息推送管")
@SaCheckPermission(value = "content:message:list", type = "admin")
public class AdminMessageController {

    private final SysMessageDao sysMessageDao;
    private final MessageService messageService;

    @GetMapping("/list")
    @Operation(summary = "消息列表")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long receiverId,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Page<SysMessage> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(SysMessage::getTitle, keyword);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(SysMessage::getType, type);
        }
        if (receiverId != null) {
            wrapper.eq(SysMessage::getReceiverId, receiverId);
        }
        wrapper.orderByDesc(SysMessage::getSendTime);

        sysMessageDao.selectPage(page, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return Result.success(result);
    }

    @PostMapping("/send")
    @Operation(summary = "发消息给用户")
    @Log(title = "发消息给用户", type = LogType.CREATE)
    public Result<Void> sendToUser(@RequestBody SendRequest request) {
        messageService.sendToUser(
                request.getReceiverId(),
                request.getType(),
                request.getTitle(),
                request.getContent(),
                request.getRelatedId());
        return Result.success(null);
    }

    @PostMapping("/broadcast")
    @Operation(summary = "发广播消息")
    @Log(title = "发广播消息", type = LogType.CREATE)
    public Result<Void> broadcast(@RequestBody SendRequest request) {
        messageService.sendToAll(
                request.getType(),
                request.getTitle(),
                request.getContent());
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除消息")
    @Log(title = "删除消息", type = LogType.DELETE)
    public Result<Void> delete(@PathVariable Long id) {
        sysMessageDao.deleteById(id);
        return Result.success(null);
    }

    @Data
    public static class SendRequest {
        private Long receiverId;
        private String type;
        private String title;
        private String content;
        private String relatedId;
    }
}
