package com.yijia.shopping.controller.h5;

import com.yijia.shopping.common.security.StpMemberUtil;
import com.yijia.shopping.common.annotation.NoRepeatSubmit;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.service.UserCacheService;
import com.yijia.shopping.common.util.PasswordUtils;
import com.yijia.shopping.entity.common.dto.LoginRequest;
import com.yijia.shopping.entity.h5.mysql.Member;
import com.yijia.shopping.entity.h5.dto.RegisterRequest;
import com.yijia.shopping.service.h5.MemberService;
import com.yijia.shopping.service.h5.mongo.SmsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * H5会员认证控制器
 */
@RestController
@RequestMapping("/h5/auth")
@RequiredArgsConstructor
@Tag(name = "H5认证", description = "H5会员登录/注册/登出")
public class H5AuthController {

    private final MemberService memberService;
    private final UserCacheService userCacheService;
    private final SmsService smsService;

    @PostMapping("/login")
    @Operation(summary = "会员登录")
    @Log(title = "会员登录", type = LogType.LOGIN)
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Member member = memberService.getByUsername(request.getUsername());
        if (member == null) {
            return Result.fail("用户名或密码错误");
        }

        // 使用BCrypt验证密码
        if (!PasswordUtils.matches(request.getPassword(), member.getPassword())) {
            return Result.fail("用户名或密码错误");
        }

        if (member.getStatus() != null && member.getStatus() == 0) {
            return Result.fail("账号已禁用");
        }

        StpMemberUtil.login(member.getId());

        // 缓存会员信息
        userCacheService.cacheMember(member);

        // 不返回密码
        member.setPassword(null);

        Map<String, Object> tokenInfo = new HashMap<>();
        tokenInfo.put("tokenName", StpMemberUtil.getTokenName());
        tokenInfo.put("tokenValue", StpMemberUtil.getTokenValue());
        tokenInfo.put("userInfo", member);

        return Result.success(tokenInfo);
    }

    @PostMapping("/register")
    @Operation(summary = "会员注册")
    @NoRepeatSubmit(lockTime = 5)
    @Log(title = "会员注册", type = LogType.CREATE)
    public Result<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        // 检查用户名是否已存在
        Member existing = memberService.getByUsername(request.getUsername());
        if (existing != null) {
            return Result.fail("用户名已存在");
        }

        // 验证短信验证码
        if (request.getCode() == null || request.getCode().isEmpty()) {
            return Result.fail("请输入验证码");
        }
        if (!smsService.verifyCode(request.getPhone(), request.getCode(), SmsService.TYPE_REGISTER)) {
            return Result.fail("验证码错误或已过期");
        }

        // 创建新会员
        Member member = new Member();
        member.setUsername(request.getUsername());
        member.setPassword(PasswordUtils.encode(request.getPassword())); // BCrypt加密
        member.setNickname(request.getNickname());
        member.setPhone(request.getPhone());
        member.setEmail(request.getEmail());
        member.setStatus(1);
        member.setCreateTime(LocalDateTime.now());
        member.setUpdateTime(LocalDateTime.now());

        memberService.save(member);

        // 注册成功后自动登录
        StpMemberUtil.login(member.getId());

        member.setPassword(null);

        Map<String, Object> tokenInfo = new HashMap<>();
        tokenInfo.put("tokenName", StpMemberUtil.getTokenName());
        tokenInfo.put("tokenValue", StpMemberUtil.getTokenValue());
        tokenInfo.put("userInfo", member);

        return Result.success(tokenInfo);
    }

    @PostMapping("/logout")
    @Operation(summary = "会员登出")
    @Log(title = "会员登出", type = LogType.LOGOUT)
    public Result<Void> logout() {
        long memberId = StpMemberUtil.getLoginIdAsLong();
        userCacheService.clearMemberCache(memberId);
        StpMemberUtil.logout();
        return Result.success(null);
    }

    @GetMapping("/info")
    @Operation(summary = "获取当前会员信息")
    public Result<Member> getInfo() {
        Long memberId = StpMemberUtil.getLoginIdAsLong();
        Member member = memberService.getById(memberId);
        if (member != null) {
            member.setPassword(null);
        }
        return Result.success(member);
    }
    @PostMapping("/reset-password")
    @Operation(summary = "重置密码")
    @Log(title = "重置密码", type = LogType.UPDATE)
    public Result<Void> resetPassword(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String code = params.get("code");
        String password = params.get("password");

        if (phone == null || phone.isEmpty()) {
            return Result.fail("手机号不能为空");
        }
        if (code == null || code.isEmpty()) {
            return Result.fail("验证码不能为空");
        }
        if (password == null || password.isEmpty()) {
            return Result.fail("新密码不能为空");
        }

        // 验证短信验证码
        if (!smsService.verifyCode(phone, code, SmsService.TYPE_RESET_PASSWORD)) {
            return Result.fail("验证码错误或已过期");
        }

        Member member = memberService.getByPhone(phone);
        if (member == null) {
            return Result.fail("该手机号未注册");
        }

        member.setPassword(PasswordUtils.encode(password));
        memberService.updateById(member);

        return Result.success(null);
    }
}
