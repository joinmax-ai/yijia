package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.h5.MemberDao;
import com.yijia.shopping.entity.h5.mysql.Member;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台会员管理控制器
 */
@RestController
@RequestMapping("/admin/member")
@RequiredArgsConstructor
@Tag(name = "后台-会员管理", description = "会员管理")
public class AdminMemberController {

    private final MemberDao memberDao;

    @GetMapping("/list")
    @Operation(summary = "会员列表")
    @SaCheckPermission(value = "member:list", type = "admin")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Page<Member> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(Member::getNickname, keyword)
                    .or()
                    .like(Member::getPhone, keyword));
        }
        if (status != null) {
            wrapper.eq(Member::getStatus, status);
        }

        wrapper.orderByDesc(Member::getCreateTime);
        memberDao.selectPage(page, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "会员详情")
    @SaCheckPermission(value = "member:list", type = "admin")
    public Result<Member> detail(@PathVariable Long id) {
        Member member = memberDao.selectById(id);
        if (member != null) {
            member.setPassword(null); // 隐藏密码
        }
        return Result.success(member);
    }

    @PutMapping
    @Operation(summary = "修改会员")
    @SaCheckPermission(value = "member:edit", type = "admin")
    @Log(title = "修改会员", type = LogType.UPDATE)
    public Result<Member> update(@RequestBody MemberUpdateRequest request) {
        Member member = memberDao.selectById(request.getId());
        if (member == null) {
            return Result.fail("会员不存在");
        }

        if (request.getNickname() != null) {
            member.setNickname(request.getNickname());
        }
        if (request.getAvatar() != null) {
            member.setAvatar(request.getAvatar());
        }
        if (request.getStatus() != null) {
            member.setStatus(request.getStatus());
        }
        member.setUpdateTime(LocalDateTime.now());
        memberDao.updateById(member);

        member.setPassword(null);
        return Result.success(member);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "修改会员状态")
    @SaCheckPermission(value = "member:edit", type = "admin")
    @Log(title = "修改会员状态", type = LogType.UPDATE)
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Member member = memberDao.selectById(id);
        if (member != null) {
            member.setStatus(status);
            member.setUpdateTime(LocalDateTime.now());
            memberDao.updateById(member);
        }
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除会员")
    @SaCheckPermission(value = "member:delete", type = "admin")
    @Log(title = "删除会员", type = LogType.DELETE)
    public Result<Void> delete(@PathVariable Long id) {
        memberDao.deleteById(id);
        return Result.success(null);
    }

    @GetMapping("/stats")
    @Operation(summary = "会员统计")
    @SaCheckPermission(value = "member:list", type = "admin")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> stats = new HashMap<>();

        // 总会员数
        Long total = memberDao.selectCount(null);
        stats.put("total", total);

        // 启用用会员
        Long active = memberDao.selectCount(
                new LambdaQueryWrapper<Member>().eq(Member::getStatus, 1));
        stats.put("active", active);

        // 今日新增
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        Long todayNew = memberDao.selectCount(
                new LambdaQueryWrapper<Member>().ge(Member::getCreateTime, todayStart));
        stats.put("todayNew", todayNew);

        return Result.success(stats);
    }

    @Data
    public static class MemberUpdateRequest {
        private Long id;
        private String nickname;
        private String avatar;
        private Integer status;
    }
}
