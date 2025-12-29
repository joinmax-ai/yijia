package com.yijia.shopping.controller.h5;

import com.yijia.shopping.common.security.StpMemberUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.annotation.NoRepeatSubmit;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.service.LogisticsService;
import com.yijia.shopping.dao.h5.OrderDao;
import com.yijia.shopping.entity.h5.mysql.Coupon;
import com.yijia.shopping.entity.h5.mysql.Order;
import com.yijia.shopping.entity.h5.dto.OrderDTO;
import com.yijia.shopping.service.h5.CouponService;
import com.yijia.shopping.service.h5.CouponStackService;
import com.yijia.shopping.service.h5.H5OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * H5订单控制器
 */
@RestController
@RequestMapping("/h5/order")
@RequiredArgsConstructor
@Tag(name = "H5-订单", description = "H5订单相关接口")
public class H5OrderController {

    private final H5OrderService h5OrderService;
    private final LogisticsService logisticsService;
    private final OrderDao orderDao;
    private final CouponService couponService;
    private final CouponStackService couponStackService;

    @PostMapping("/confirm")
    @Operation(summary = "确认订单")
    public Result<Map<String, Object>> confirm(@RequestBody OrderDTO.ConfirmRequest request) {
        Long memberId = StpMemberUtil.getLoginIdAsLong();
        Object[] result = h5OrderService.confirmOrder(memberId, request.getCartIds());
        String error = (String) result[0];
        if (error != null) {
            return Result.fail(error);
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) result[1];
        return Result.success(data);
    }

    @PostMapping("/submit")
    @Operation(summary = "提交订单")
    @NoRepeatSubmit(lockTime = 5, keyPrefix = "order_submit")
    @Log(title = "提交订单", type = LogType.CREATE)
    public Result<Map<String, Object>> submit(@RequestBody OrderDTO.SubmitRequest request) {
        Long memberId = StpMemberUtil.getLoginIdAsLong();
        Object[] result = h5OrderService.submitOrder(memberId, request);
        String error = (String) result[0];
        if (error != null) {
            return Result.fail(error);
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) result[1];
        return Result.success(data);
    }

    @GetMapping("/list")
    @Operation(summary = "订单列表")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long memberId = StpMemberUtil.getLoginIdAsLong();

        Map<String, Object> result = h5OrderService.getOrderListWithItems(memberId, status, pageNo, pageSize);
        return Result.success(result);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "订单详情")
    public Result<Map<String, Object>> detail(@PathVariable String orderId) {
        Long memberId = StpMemberUtil.getLoginIdAsLong();
        Object[] result = h5OrderService.getOrderDetail(memberId, orderId);
        String error = (String) result[0];
        if (error != null) {
            return Result.fail(error);
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) result[1];
        return Result.success(data);
    }

    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "取消订单")
    @Log(title = "取消订单", type = LogType.UPDATE)
    public Result<Void> cancel(@PathVariable String orderId,
            @RequestBody(required = false) OrderDTO.CancelRequest request) {
        Long memberId = StpMemberUtil.getLoginIdAsLong();
        String reason = request != null ? request.getReason() : null;
        String error = h5OrderService.cancelOrder(memberId, orderId, reason);
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success(null);
    }

    @PostMapping("/{orderId}/receive")
    @Operation(summary = "确认收货")
    @Log(title = "确认收货", type = LogType.UPDATE)
    public Result<Void> receive(@PathVariable String orderId) {
        Long memberId = StpMemberUtil.getLoginIdAsLong();
        String error = h5OrderService.confirmReceive(memberId, orderId);
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success(null);
    }

    @GetMapping("/{orderId}/logistics")
    @Operation(summary = "查看物流")
    public Result<Map<String, Object>> logistics(@PathVariable String orderId) {

        // 查询订单获取物流信息
        Order order = orderDao.selectById(orderId);
        if (order == null || order.getLogisticsTrackingNo() == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("company", "");
            result.put("trackingNo", "");
            result.put("traces", java.util.Collections.emptyList());
            return Result.success(result);
        }

        // 调用物流查询服务
        LogisticsService.LogisticsResult logisticsResult = logisticsService.query(
                order.getLogisticsCompany(), order.getLogisticsTrackingNo());

        Map<String, Object> result = new HashMap<>();
        result.put("company", order.getLogisticsCompany());
        result.put("trackingNo", order.getLogisticsTrackingNo());
        result.put("status", logisticsResult.getStatus());
        result.put("traces", logisticsResult.getTraces());
        return Result.success(result);
    }

    @GetMapping("/coupon/recommend")
    @Operation(summary = "推荐最优优惠券组合")
    public Result<Map<String, Object>> recommendCoupons(
            @RequestParam BigDecimal orderAmount) {
        Long memberId = StpMemberUtil.getLoginIdAsLong();

        // 获取用户可用优惠券
        List<Coupon> availableCoupons = couponService.getMemberAvailableCoupons(memberId);

        // 计算最优组合
        List<Coupon> bestCombination = couponStackService.getBestCouponCombination(availableCoupons, orderAmount);
        CouponStackService.CouponResult result = couponStackService.applyCoupons(bestCombination, orderAmount);

        Map<String, Object> data = new HashMap<>();
        data.put("availableCoupons", availableCoupons);
        data.put("recommendCoupons", bestCombination);
        data.put("discountAmount", result.getDiscountAmount());
        data.put("payAmount", result.getPayAmount());
        data.put("details", result.getDiscountDetails());
        return Result.success(data);
    }

    @PostMapping("/buyNow/confirm")
    @Operation(summary = "立即购买 - 确认订单")
    public Result<Map<String, Object>> buyNowConfirm(@RequestBody OrderDTO.BuyNowRequest request) {
        Long memberId = StpMemberUtil.getLoginIdAsLong();
        Object[] result = h5OrderService.buyNowConfirm(memberId, request.getSku(), request.getQuantity());
        String error = (String) result[0];
        if (error != null) {
            return Result.fail(error);
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) result[1];
        return Result.success(data);
    }

    @PostMapping("/buyNow/submit")
    @Operation(summary = "立即购买 - 提交订单")
    @NoRepeatSubmit(lockTime = 5, keyPrefix = "buy_now_submit")
    @Log(title = "立即购买", type = LogType.CREATE)
    public Result<Map<String, Object>> buyNowSubmit(@RequestBody OrderDTO.BuyNowRequest request) {
        Long memberId = StpMemberUtil.getLoginIdAsLong();
        Object[] result = h5OrderService.buyNowSubmit(memberId, request);
        String error = (String) result[0];
        if (error != null) {
            return Result.fail(error);
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) result[1];
        return Result.success(data);
    }
}
