package com.yijia.shopping.controller.h5;

import com.yijia.shopping.common.security.StpMemberUtil;
import com.alibaba.fastjson2.JSONObject;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.service.WechatOpenService;
import com.yijia.shopping.dao.h5.MemberDao;
import com.yijia.shopping.entity.h5.mysql.Member;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 微信扫码登录控制器
 */
@Slf4j
@RestController
@RequestMapping("/wechat")
@RequiredArgsConstructor
@Tag(name = "微信登录", description = "微信扫码登录")
public class WechatLoginController {

    private final WechatOpenService wechatOpenService;
    private final MemberDao memberDao;

    /**
     * 获取微信扫码登录URL
     */
    @GetMapping("/login/url")
    @Operation(summary = "获取扫码登录URL")
    public Result<Map<String, String>> getLoginUrl() {
        Map<String, String> result = wechatOpenService.getLoginUrl();
        return Result.success(result);
    }

    /**
     * 微信扫码登录回调
     */
    @GetMapping("/callback")
    @Operation(summary = "扫码登录回调")
    public Result<Map<String, Object>> callback(
            @RequestParam String code,
            @RequestParam String state) {

        // 验证state防止CSRF
        if (!wechatOpenService.verifyState(state)) {
            return Result.error("登录已过期，请重新扫码");
        }

        // 用code换取access_token
        JSONObject tokenResult = wechatOpenService.getAccessToken(code);
        if (tokenResult == null || tokenResult.containsKey("errcode")) {
            String errMsg = tokenResult != null ? tokenResult.getString("errmsg") : "获取token失败";
            log.error("微信登录获取token失败: {}", errMsg);
            return Result.error("微信登录失败: " + errMsg);
        }

        String accessToken = tokenResult.getString("access_token");
        String openId = tokenResult.getString("openid");
        String unionId = tokenResult.getString("unionid");

        // 获取用户信息
        JSONObject userInfo = wechatOpenService.getUserInfo(accessToken, openId);
        if (userInfo == null || userInfo.containsKey("errcode")) {
            return Result.error("获取用户信息失败");
        }

        // 查找或创建用户
        Member member = findOrCreateMember(openId, unionId, userInfo);

        // 登录
        StpMemberUtil.login(member.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("token", StpMemberUtil.getTokenValue());
        result.put("member", member);
        return Result.success(result);
    }

    /**
     * 检查登录状态（轮询接口）
     */
    @GetMapping("/login/check")
    @Operation(summary = "检查登录状态")
    public Result<Map<String, Object>> checkLoginStatus(@RequestParam String state) {
        Map<String, Object> result = new HashMap<>();
        result.put("loggedIn", false);
        result.put("state", state);
        return Result.success(result);
    }

    /**
     * 查找或创建会员
     */
    private Member findOrCreateMember(String openId, String unionId, JSONObject userInfo) {
        Member member = memberDao.selectByOpenId(openId);

        if (member == null && unionId != null) {
            member = memberDao.selectByUnionId(unionId);
        }

        if (member == null) {
            member = new Member();
            member.setOpenId(openId);
            member.setUnionId(unionId);
            member.setNickname(userInfo.getString("nickname"));
            member.setAvatar(userInfo.getString("headimgurl"));
            member.setGender(userInfo.getInteger("sex"));
            member.setProvince(userInfo.getString("province"));
            member.setCity(userInfo.getString("city"));
            member.setStatus(1);
            member.setCreateTime(LocalDateTime.now());
            memberDao.insert(member);
            log.info("微信登录创建新用户: openId={}, nickname={}", openId, member.getNickname());
        } else {
            member.setNickname(userInfo.getString("nickname"));
            member.setAvatar(userInfo.getString("headimgurl"));
            member.setUpdateTime(LocalDateTime.now());
            memberDao.updateById(member);
        }

        return member;
    }
}
