package com.yijia.shopping.controller.h5;

import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.service.SmsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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

    @PostMapping("/send")
    @Operation(summary = "发验证码")
    public Result<Void> sendCode(@RequestBody SendCodeRequest request) {
        if (request.getPhone() == null || request.getPhone().length() != 11) {
            return Result.fail("请输入正确的手机号");
        }

        boolean sent = smsService.sendVerifyCode(request.getPhone());
        if (sent) {
            return Result.success(null);
        } else {
            return Result.fail("发过于频繁，请稍后再试");
        }
    }

    @PostMapping("/verify")
    @Operation(summary = "验证验证")
    public Result<Boolean> verifyCode(@RequestBody VerifyCodeRequest request) {
        if (request.getPhone() == null || request.getCode() == null) {
            return Result.fail("参数不完整");
        }

        boolean valid = smsService.verifyCode(request.getPhone(), request.getCode());
        return Result.success(valid);
    }

    @Data
    public static class SendCodeRequest {
        private String phone;
    }

    @Data
    public static class VerifyCodeRequest {
        private String phone;
        private String code;
    }
}
