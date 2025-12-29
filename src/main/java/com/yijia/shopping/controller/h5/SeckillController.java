package com.yijia.shopping.controller.h5;

import cn.dev33.satoken.stp.StpUtil;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.h5.mysql.SeckillActivity;
import com.yijia.shopping.entity.h5.mysql.SeckillProduct;
import com.yijia.shopping.service.h5.SeckillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.yijia.shopping.common.annotation.NoRepeatSubmit;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * H5秒杀控制器
 */
@RestController
@RequestMapping("/h5/seckill")
@RequiredArgsConstructor
@Tag(name = "H5-秒杀", description = "秒杀活动相关接口")
public class SeckillController {

    private final SeckillService seckillService;

    @GetMapping("/activities")
    @Operation(summary = "进行中的秒杀活动")
    public Result<List<SeckillActivity>> activities() {
        return Result.success(seckillService.getActiveActivities());
    }

    @GetMapping("/products/{activityId}")
    @Operation(summary = "活动秒杀商品")
    public Result<List<SeckillProduct>> products(@PathVariable Long activityId) {
        return Result.success(seckillService.getActivityProducts(activityId));
    }

    @PostMapping("/order")
    @Operation(summary = "秒杀下单")
    @NoRepeatSubmit(lockTime = 3, keyPrefix = "seckill_order")
    @Log(title = "秒杀下单", type = LogType.CREATE)
    public Result<Map<String, Object>> order(@RequestBody SeckillRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        SeckillService.SeckillResult result = seckillService.seckill(
                memberId,
                request.getSeckillProductId(),
                request.getQuantity() != null ? request.getQuantity() : 1);

        if (!result.isSuccess()) {
            return Result.fail(result.getMessage());
        }

        Map<String, Object> data = new HashMap<>();
        data.put("orderId", result.getOrderId());
        data.put("payAmount", result.getPayAmount());
        data.put("message", result.getMessage());
        return Result.success(data);
    }

    @PostMapping("/cancel/{orderId}")
    @Operation(summary = "取消秒杀订单")
    public Result<Void> cancel(@PathVariable String orderId) {
        StpUtil.checkLogin();
        seckillService.cancelOrder(orderId);
        return Result.success(null);
    }

    @Data
    public static class SeckillRequest {
        private Long seckillProductId;
        private Integer quantity;
    }
}
