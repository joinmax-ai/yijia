package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.h5.mongo.SmsRecordDoc;
import com.yijia.shopping.service.h5.mongo.SmsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台短信记录管理控制器
 */
@RestController
@RequestMapping("/admin/sms")
@RequiredArgsConstructor
@SaCheckLogin(type = "admin")
@Tag(name = "后台-短信记录", description = "短信记录管理接口")
public class AdminSmsController {

    private final SmsService smsService;

    @GetMapping("/records")
    @Operation(summary = "获取短信记录列表")
    @Log(title = "查询短信记录", type = LogType.QUERY)
    public Result<Map<String, Object>> getRecords(
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer type,
            @RequestParam(defaultValue = "100") Integer limit) {

        List<SmsRecordDoc> records = smsService.getRecords(phone, type, limit);

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", records.size());

        return Result.success(result);
    }

    @GetMapping("/types")
    @Operation(summary = "获取短信类型列表")
    public Result<List<Map<String, Object>>> getTypes() {
        List<Map<String, Object>> types = List.of(
                Map.of("value", 1, "label", "注册"),
                Map.of("value", 2, "label", "登录"),
                Map.of("value", 3, "label", "绑定手机"),
                Map.of("value", 4, "label", "重置密码"));
        return Result.success(types);
    }
}
