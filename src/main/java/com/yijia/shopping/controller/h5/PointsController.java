package com.yijia.shopping.controller.h5;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.h5.mysql.MemberPoints;
import com.yijia.shopping.service.h5.PointsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * H5会员积分控制器
 */
@RestController
@RequestMapping("/h5/points")
@RequiredArgsConstructor
@Tag(name = "H5-会员积分", description = "积分相关接口")
public class PointsController {

    private final PointsService pointsService;

    @GetMapping("/balance")
    @Operation(summary = "获取积分余额")
    public Result<Map<String, Object>> getBalance(@RequestAttribute Long memberId) {
        Integer balance = pointsService.getBalance(memberId);
        Map<String, Object> result = new HashMap<>();
        result.put("balance", balance);
        return Result.success(result);
    }

    @GetMapping("/history")
    @Operation(summary = "积分记录")
    public Result<Map<String, Object>> getHistory(
            @RequestAttribute Long memberId,
            @RequestParam(required = false) Integer type,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Page<MemberPoints> page = pointsService.getPointsHistory(memberId, type, pageNo, pageSize);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return Result.success(result);
    }

    @PostMapping("/sign")
    @Operation(summary = "每日签到")
    public Result<MemberPoints> sign(@RequestAttribute Long memberId) {
        MemberPoints record = pointsService.earnFromSign(memberId);
        if (record == null) {
            return Result.fail("今日已签收到");
        }
        return Result.success(record);
    }

    @GetMapping("/sign/status")
    @Operation(summary = "签到状态")
    public Result<Map<String, Object>> signStatus(@RequestAttribute Long memberId) {
        // 检查今天是否已签收到
        MemberPoints record = pointsService.earnFromSign(memberId);
        Map<String, Object> result = new HashMap<>();
        result.put("signed", record == null);
        result.put("balance", pointsService.getBalance(memberId));
        return Result.success(result);
    }
}
