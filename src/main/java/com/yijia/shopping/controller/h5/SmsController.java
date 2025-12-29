package com.yijia.shopping.controller.h5;

import cn.dev33.satoken.stp.StpUtil;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.h5.mysql.Member;
import com.yijia.shopping.service.h5.MemberService;
import com.yijia.shopping.service.h5.mongo.SmsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 短信验证控制器
 */
@RestController
@RequestMapping("/h5/sms")
@RequiredArgsConstructor
@Tag(name = "H5-短信验证", description = "短信验证码相关接口")
public class SmsController {

    private final SmsService smsService;
    private final MemberService memberService;

    @PostMapping("/send")
    @Operation(summary = "发送验证码")
    public Result<Void> sendCode(@RequestBody SendCodeRequest request, HttpServletRequest httpRequest) {
        if (request.getPhone() == null || request.getPhone().length() != 11) {
            return Result.fail("请输入正确的手机号");
        }

        // 检查发送频率
        if (!smsService.canSend(request.getPhone())) {
            return Result.fail("发送过于频繁，请稍后再试");
        }

        // 获取当前登录用户ID
        Long memberId = null;
        try {
            if (StpUtil.isLogin()) {
                memberId = StpUtil.getLoginIdAsLong();
            }
        } catch (Exception ignored) {
        }

        // 发送验证码
        Integer type = request.getType() != null ? request.getType() : SmsService.TYPE_BIND_PHONE;
        String ip = getClientIp(httpRequest);
        smsService.sendCode(request.getPhone(), type, memberId, ip);

        return Result.success(null);
    }

    @PostMapping("/verify")
    @Operation(summary = "验证验证码")
    public Result<Boolean> verifyCode(@RequestBody VerifyCodeRequest request) {
        if (request.getPhone() == null || request.getCode() == null) {
            return Result.fail("参数不完整");
        }

        Integer type = request.getType() != null ? request.getType() : SmsService.TYPE_BIND_PHONE;
        boolean valid = smsService.verifyCode(request.getPhone(), request.getCode(), type);

        if (valid) {
            return Result.success(true);
        } else {
            return Result.fail("验证码错误或已过期");
        }
    }

    @PostMapping("/bind-phone")
    @Operation(summary = "绑定手机号")
    public Result<Void> bindPhone(@RequestBody VerifyCodeRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        String phone = request.getPhone();
        String code = request.getCode();

        if (phone == null || phone.length() != 11) {
            return Result.fail("请输入正确的手机号");
        }

        if (code == null || code.length() != 6) {
            return Result.fail("请输入验证码");
        }

        // 验证验证码
        boolean verified = smsService.verifyCode(phone, code, SmsService.TYPE_BIND_PHONE);
        if (!verified) {
            return Result.fail("验证码错误或已过期");
        }

        // 检查手机号是否已被其他用户绑定
        Member existingMember = memberService.getByPhone(phone);
        if (existingMember != null && !existingMember.getId().equals(memberId)) {
            return Result.fail("该手机号已被其他账号绑定");
        }

        // 更新手机号
        Member member = memberService.getById(memberId);
        if (member == null) {
            return Result.fail("用户不存在");
        }

        member.setPhone(phone);
        memberService.updateById(member);

        return Result.success(null);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    @Data
    public static class SendCodeRequest {
        private String phone;
        private Integer type;
    }

    @Data
    public static class VerifyCodeRequest {
        private String phone;
        private String code;
        private Integer type;
    }
}
