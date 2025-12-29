package com.yijia.shopping.controller.h5;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.annotation.NoRepeatSubmit;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.h5.mysql.ReturnApply;
import com.yijia.shopping.entity.h5.dto.ReturnDTO;
import com.yijia.shopping.service.h5.ReturnService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * H5款货控制器
 */
@RestController
@RequestMapping("/h5/return")
@RequiredArgsConstructor
@Tag(name = "H5-款货管理", description = "H5款货申请及管理接口")
public class ReturnController {

    private final ReturnService returnService;

    @PostMapping("/apply")
    @Operation(summary = "申请退款货")
    @NoRepeatSubmit(lockTime = 5)
    public Result<ReturnApply> apply(@RequestBody ReturnDTO.ApplyRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        ReturnApply apply = new ReturnApply();
        apply.setOrderId(request.getOrderId());
        apply.setOrderItemId(request.getOrderItemId());
        apply.setReason(request.getReason());
        apply.setDescription(request.getDescription());
        apply.setImages(request.getImages() != null ? String.join(",", request.getImages()) : null);

        Object[] result = returnService.applyReturn(memberId, apply);
        String error = (String) result[0];
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success((ReturnApply) result[1]);
    }

    @GetMapping("/list")
    @Operation(summary = "款货列表")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        Page<ReturnApply> page = returnService.getReturnList(memberId, status, pageNo, pageSize);

        Map<String, Object> result = new HashMap<>();
        result.put("total", page.getTotal());
        result.put("pageNo", page.getCurrent());
        result.put("pageSize", page.getSize());
        result.put("list", page.getRecords());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "退款货详情")
    public Result<ReturnApply> detail(@PathVariable Long id) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        Object[] result = returnService.getById(memberId, id);
        String error = (String) result[0];
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success((ReturnApply) result[1]);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "取消退款货")
    public Result<Void> cancel(@PathVariable Long id) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        String error = returnService.cancelReturn(memberId, id);
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success(null);
    }

    @PostMapping("/{id}/logistics")
    @Operation(summary = "填写物流")
    public Result<Void> logistics(@PathVariable Long id, @RequestBody ReturnDTO.LogisticsRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        String error = returnService.updateLogistics(memberId, id, request.getLogisticsCompany(),
                request.getLogisticsNo());
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success(null);
    }
}
