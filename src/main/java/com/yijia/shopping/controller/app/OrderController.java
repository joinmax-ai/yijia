package com.yijia.shopping.controller.app;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.yijia.shopping.common.enums.ErrorCode;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.h5.Order;
import com.yijia.shopping.entity.h5.OrderItem;
import com.yijia.shopping.service.h5.OrderService;
import com.yijia.shopping.service.h5.TokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
@Tag(name = "订单接口", description = "订单相关接口")
public class OrderController {

    private final TokenService tokenService;
    private final OrderService orderService;
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @PostMapping("/push")
    @Operation(summary = "订单推送")
    public Result<Map<String, Object>> receiveOrder(@RequestParam String access_token, @RequestParam String orderData,
            @RequestParam String timestamp, @RequestParam String sign) {
        if (!tokenService.validateToken(access_token))
            return Result.fail(ErrorCode.TOKEN_INVALID);
        JSONObject orderJson = JSON.parseObject(orderData);
        String mallOrderId = orderJson.getString("mallOrderId");
        Order existingOrder = orderService.getByMallOrderId(mallOrderId);
        if (existingOrder != null) {
            Map<String, Object> result = new HashMap<>();
            result.put("orderId", existingOrder.getOrderId());
            result.put("mallOrderId", existingOrder.getMallOrderId());
            result.put("status", existingOrder.getStatus());
            return Result.success(result);
        }
        Order order = orderService.receiveOrder(orderJson);
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.getOrderId());
        result.put("mallOrderId", order.getMallOrderId());
        result.put("status", order.getStatus());
        result.put("acceptTime", LocalDateTime.now().format(DATETIME_FORMATTER));
        return Result.success(result);
    }

    @PostMapping("/detail")
    @Operation(summary = "订单详情")
    public Result<Map<String, Object>> getDetail(@RequestParam String access_token,
            @RequestParam(required = false) String orderId,
            @RequestParam(required = false) String mallOrderId, @RequestParam String timestamp,
            @RequestParam String sign) {
        if (!tokenService.validateToken(access_token))
            return Result.fail(ErrorCode.TOKEN_INVALID);
        Order order = orderId != null ? orderService.getByOrderId(orderId) : orderService.getByMallOrderId(mallOrderId);
        if (order == null)
            return Result.fail(ErrorCode.ORDER_NOT_FOUND);
        List<OrderItem> items = orderService.getOrderItems(order.getOrderId());
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.getOrderId());
        result.put("mallOrderId", order.getMallOrderId());
        result.put("status", order.getStatus());
        result.put("totalAmount", order.getTotalAmount());
        List<Map<String, Object>> itemList = new ArrayList<>();
        for (OrderItem item : items) {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("sku", item.getSku());
            itemMap.put("name", item.getName());
            itemMap.put("quantity", item.getQuantity());
            itemMap.put("price", item.getPrice());
            itemList.add(itemMap);
        }
        result.put("items", itemList);
        return Result.success(result);
    }

    @PostMapping("/cancel")
    @Operation(summary = "取消订单")
    public Result<Map<String, Object>> cancel(@RequestParam String access_token, @RequestParam String orderId,
            @RequestParam String mallOrderId, @RequestParam String reason, @RequestParam String timestamp,
            @RequestParam String sign) {
        if (!tokenService.validateToken(access_token))
            return Result.fail(ErrorCode.TOKEN_INVALID);
        Order order = orderService.getByOrderId(orderId);
        if (order == null)
            return Result.fail(ErrorCode.ORDER_NOT_FOUND);
        if (order.getStatus() >= 3)
            return Result.fail(ErrorCode.ORDER_SHIPPED);
        boolean success = orderService.cancelOrder(orderId, reason);
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("cancelled", success);
        result.put("cancelTime", LocalDateTime.now().format(DATETIME_FORMATTER));
        return Result.success(result);
    }
}
