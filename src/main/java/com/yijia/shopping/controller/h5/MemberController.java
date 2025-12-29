package com.yijia.shopping.controller.h5;

import cn.dev33.satoken.stp.StpUtil;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.util.PasswordUtils;
import com.yijia.shopping.entity.h5.mysql.Member;
import com.yijia.shopping.entity.h5.dto.MemberDTO;
import com.yijia.shopping.entity.h5.mysql.MemberLevel;
import com.yijia.shopping.service.h5.CouponService;
import com.yijia.shopping.service.h5.MemberLevelService;
import com.yijia.shopping.service.h5.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 会员中心控制器
 */
@RestController
@RequestMapping("/h5/member")
@RequiredArgsConstructor
@Tag(name = "H5-会员中心", description = "会员中心相关接口")
public class MemberController {

    private final MemberService memberService;
    private final MemberLevelService memberLevelService;
    private final CouponService couponService;

    @GetMapping("/info")
    @Operation(summary = "会员信息")
    public Result<Member> info() {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        Member member = memberService.getById(memberId);
        if (member != null) {
            member.setPassword(null);
        }
        return Result.success(member);
    }

    @PutMapping("/info")
    @Operation(summary = "修改信息")
    @Log(title = "修改会员信息", type = LogType.UPDATE)
    public Result<Member> updateInfo(@RequestBody MemberDTO.UpdateInfoRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        Member member = memberService.getById(memberId);
        if (member == null) {
            return Result.fail("用户不存在");
        }

        if (request.getNickname() != null) {
            member.setNickname(request.getNickname());
        }
        if (request.getAvatar() != null) {
            member.setAvatar(request.getAvatar());
        }
        if (request.getEmail() != null) {
            member.setEmail(request.getEmail());
        }

        memberService.updateById(member);
        member.setPassword(null);
        return Result.success(member);
    }

    @PutMapping("/password")
    @Operation(summary = "修改密码")
    @Log(title = "修改密码", type = LogType.UPDATE)
    public Result<Void> updatePassword(@RequestBody MemberDTO.UpdatePasswordRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        Member member = memberService.getById(memberId);
        if (member == null) {
            return Result.fail("用户不存在");
        }

        // 使用BCrypt验证旧密
        if (!PasswordUtils.matches(request.getOldPassword(), member.getPassword())) {
            return Result.fail("原密码错误");
        }

        // 使用BCrypt加密新密
        member.setPassword(PasswordUtils.encode(request.getNewPassword()));
        memberService.updateById(member);

        return Result.success(null);
    }

    @GetMapping("/points")
    @Operation(summary = "我的积分")
    public Result<Map<String, Object>> points() {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        Member member = memberService.getById(memberId);
        MemberLevel level = memberLevelService.getMemberLevel(memberId);

        Map<String, Object> result = new HashMap<>();
        result.put("points", member != null && member.getPoints() != null ? member.getPoints() : 0);
        result.put("growthValue", member != null && member.getGrowthValue() != null ? member.getGrowthValue() : 0);
        result.put("levelName", level != null ? level.getName() : "普通会员");
        result.put("levelId", level != null ? level.getId() : null);
        return Result.success(result);
    }

    @GetMapping("/points/history")
    @Operation(summary = "积分记录")
    public Result<Map<String, Object>> pointsHistory(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        StpUtil.checkLogin();

        // 积分历史记录需要新建积分记录表，目前返回空列表
        Map<String, Object> result = new HashMap<>();
        result.put("total", 0);
        result.put("list", Collections.emptyList());
        return Result.success(result);
    }

    @GetMapping("/coupons")
    @Operation(summary = "我的优惠券")
    public Result<Map<String, Object>> coupons(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        // 调用CouponService获取用户优惠券
        Map<String, Object> result = couponService.getMemberCoupons(memberId, status, pageNo, pageSize);
        return Result.success(result);
    }
}
