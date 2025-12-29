package com.yijia.shopping.controller.app;

import com.yijia.shopping.common.security.StpMemberUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.security.StpMemberUtil;
import com.yijia.shopping.common.service.WechatMiniService;
import com.yijia.shopping.dao.h5.MemberDao;
import com.yijia.shopping.entity.h5.mysql.Member;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * App控制器 (App端登录与用户信息)
 */
@Slf4j
@RestController
@RequestMapping("/api/app")
@RequiredArgsConstructor
@Tag(name = "App", description = "App相关接口")
public class AppAuthController {

    private final WechatMiniService wechatMiniService;
    private final MemberDao memberDao;

    @PostMapping("/login")
    @Operation(summary = "App登录")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        // 微信登录换取openid
        WechatMiniService.LoginResult loginResult = wechatMiniService.login(request.getCode());

        if (!loginResult.isSuccess()) {
            return Result.fail(loginResult.getErrorMsg());
        }

        String openId = loginResult.getOpenId();

        // 查找或创建会员
        Member member = memberDao.selectOne(
                new LambdaQueryWrapper<Member>().eq(Member::getOpenId, openId));

        if (member == null) {
            // 新用户，自动注册
            member = new Member();
            member.setOpenId(openId);
            member.setUnionId(loginResult.getUnionId());
            member.setNickname("App用户");
            member.setStatus(1);
            member.setCreateTime(LocalDateTime.now());
            memberDao.insert(member);
            log.info("App新用户注册: openId={}", openId);
        }

        // 登录
        StpMemberUtil.login(member.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("token", StpMemberUtil.getTokenValue());
        data.put("memberId", member.getId());
        data.put("nickname", member.getNickname());
        data.put("avatar", member.getAvatar());
        data.put("phone", member.getPhone());
        data.put("isNew", member.getPhone() == null);
        return Result.success(data);
    }

    @PostMapping("/phone")
    @Operation(summary = "获取手机号")
    public Result<Map<String, Object>> getPhone(@RequestBody PhoneRequest request) {
        Long memberId = StpMemberUtil.getLoginIdAsLong();

        Member member = memberDao.selectById(memberId);
        if (member == null) {
            return Result.fail("用户不存在");
        }

        // 解密手机号
        String phone = wechatMiniService.decryptPhoneNumber(
                member.getOpenId(),
                request.getEncryptedData(),
                request.getIv());

        if (phone == null) {
            return Result.fail("获取手机号失败");
        }

        // 更新会员手机号
        member.setPhone(phone);
        memberDao.updateById(member);

        Map<String, Object> data = new HashMap<>();
        data.put("phone", phone);
        return Result.success(data);
    }

    @PostMapping("/userinfo")
    @Operation(summary = "获取用户信息")
    public Result<Map<String, Object>> getUserInfo(@RequestBody UserInfoRequest request) {
        Long memberId = StpMemberUtil.getLoginIdAsLong();

        Member member = memberDao.selectById(memberId);
        if (member == null) {
            return Result.fail("用户不存在");
        }

        // 解密用户信息
        WechatMiniService.UserInfo userInfo = wechatMiniService.decryptUserInfo(
                member.getOpenId(),
                request.getEncryptedData(),
                request.getIv());

        if (userInfo != null) {
            // 更新会员信息
            member.setNickname(userInfo.getNickname());
            member.setAvatar(userInfo.getAvatar());
            member.setGender(userInfo.getGender());
            memberDao.updateById(member);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("nickname", member.getNickname());
        data.put("avatar", member.getAvatar());
        return Result.success(data);
    }

    @Data
    public static class LoginRequest {
        private String code;
    }

    @Data
    public static class PhoneRequest {
        private String encryptedData;
        private String iv;
    }

    @Data
    public static class UserInfoRequest {
        private String encryptedData;
        private String iv;
    }
}
