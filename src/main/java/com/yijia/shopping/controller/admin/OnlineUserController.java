package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.service.UserCacheService;
import com.yijia.shopping.entity.admin.SysUser;
import com.yijia.shopping.entity.h5.Member;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 在线用户管理控制器
 */
@RestController
@RequestMapping("/admin/online")
@RequiredArgsConstructor
@Tag(name = "后台-在线用户管理", description = "在线用户列表和踢出功")
public class OnlineUserController {

    private final UserCacheService userCacheService;

    @GetMapping("/admin/list")
    @Operation(summary = "在线后台用户列表")
    @SaCheckPermission("monitor:online:list")
    @Log(title = "在线用户列表", type = LogType.QUERY)
    public Result<Map<String, Object>> listAdminUsers() {
        List<SysUser> users = userCacheService.getOnlineAdminUsers();
        List<Long> userIds = userCacheService.getOnlineAdminUserIds();

        Map<String, Object> result = new HashMap<>();
        result.put("total", userIds.size());
        result.put("list", users);

        return Result.success(result);
    }

    @PostMapping("/admin/kick/{userId}")
    @Operation(summary = "踢出后台用户")
    @SaCheckPermission("monitor:online:kick")
    @Log(title = "踢出用户", type = LogType.OTHER)
    public Result<Void> kickAdminUser(@PathVariable Long userId) {
        // 不允许踢出超级管理员
        if (userId == 1L) {
            return Result.fail("不允许踢出超级管理员");
        }
        userCacheService.kickAdminUser(userId);
        return Result.success(null);
    }

    @GetMapping("/member/list")
    @Operation(summary = "在线H5会员列表")
    @SaCheckPermission("monitor:online:list")
    @Log(title = "在线会员列表", type = LogType.QUERY)
    public Result<Map<String, Object>> listMembers() {
        List<Member> members = userCacheService.getOnlineMembers();
        List<Long> memberIds = userCacheService.getOnlineMemberIds();

        Map<String, Object> result = new HashMap<>();
        result.put("total", memberIds.size());
        result.put("list", members);

        return Result.success(result);
    }

    @PostMapping("/member/kick/{memberId}")
    @Operation(summary = "踢出H5会员")
    @SaCheckPermission("monitor:online:kick")
    @Log(title = "踢出会员", type = LogType.OTHER)
    public Result<Void> kickMember(@PathVariable Long memberId) {
        userCacheService.kickMember(memberId);
        return Result.success(null);
    }

    @GetMapping("/stats")
    @Operation(summary = "在线用户统计")
    @SaCheckPermission("monitor:online:list")
    @Log(title = "在线用户统计", type = LogType.QUERY)
    public Result<Map<String, Object>> stats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("adminCount", userCacheService.getOnlineAdminUserIds().size());
        stats.put("memberCount", userCacheService.getOnlineMemberIds().size());
        return Result.success(stats);
    }
}
