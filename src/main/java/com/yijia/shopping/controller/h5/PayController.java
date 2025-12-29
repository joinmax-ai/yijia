package com.yijia.shopping.controller.h5;

import cn.dev33.satoken.stp.StpUtil;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.service.AlipayService;
import com.yijia.shopping.common.service.WechatPayService;
import com.yijia.shopping.dao.h5.OrderDao;
import com.yijia.shopping.entity.h5.mysql.Order;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * H5支付控制器
 */
@Slf4j
@RestController
@RequestMapping("/h5/pay")
@RequiredArgsConstructor
@Tag(name = "H5-支付", description = "支付相关接口")
public class PayController {

    private final WechatPayService wechatPayService;
    private final AlipayService alipayService;
    private final OrderDao orderDao;

    @PostMapping("/wechat")
    @Operation(summary = "微信支付")
    public Result<Map<String, Object>> wechatPay(@RequestBody PayRequest request) {
        StpUtil.checkLogin();

        // 查询订单
        Order order = orderDao.selectById(request.getOrderId());
        if (order == null) {
            return Result.fail("订单不存在");
        }
        if (order.getStatus() != 0) {
            return Result.fail("订单状态不正确");
        }

        // 创建微信支付
        WechatPayService.PayResult result = wechatPayService.createOrder(
                order.getOrderId(),
                order.getPayAmount(),
                "订单支付",
                request.getOpenId());

        if (!result.isSuccess()) {
            return Result.fail(result.getErrorMsg());
        }

        Map<String, Object> data = new HashMap<>();
        data.put("prepayId", result.getPrepayId());
        data.put("payParams", result.getPayParams());
        return Result.success(data);
    }

    @PostMapping("/alipay")
    @Operation(summary = "支付宝支")
    public Result<Map<String, Object>> alipay(@RequestBody PayRequest request) {
        StpUtil.checkLogin();

        // 查询订单
        Order order = orderDao.selectById(request.getOrderId());
        if (order == null) {
            return Result.fail("订单不存在");
        }
        if (order.getStatus() != 0) {
            return Result.fail("订单状态不正确");
        }

        // 创建支付宝支
        AlipayService.PayResult result;
        if ("h5".equals(request.getPayType())) {
            result = alipayService.createH5PayOrder(
                    order.getOrderId(),
                    order.getPayAmount(),
                    "订单支付");
        } else {
            result = alipayService.createAppPayOrder(
                    order.getOrderId(),
                    order.getPayAmount(),
                    "订单支付");
        }

        if (!result.isSuccess()) {
            return Result.fail(result.getErrorMsg());
        }

        Map<String, Object> data = new HashMap<>();
        data.put("orderString", result.getOrderString());
        data.put("payUrl", result.getPayUrl());
        return Result.success(data);
    }

    @GetMapping("/status/{orderId}")
    @Operation(summary = "查询支付状态")
    public Result<Map<String, Object>> queryStatus(@PathVariable String orderId) {
        StpUtil.checkLogin();

        Order order = orderDao.selectById(orderId);
        if (order == null) {
            return Result.fail("订单不存在");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("orderId", orderId);
        data.put("status", order.getStatus());
        data.put("paid", order.getStatus() > 0);
        return Result.success(data);
    }

    @Data
    public static class PayRequest {
        private String orderId;
        private String openId; // 微信支付款
        private String payType; // h5 / app
    }
}
