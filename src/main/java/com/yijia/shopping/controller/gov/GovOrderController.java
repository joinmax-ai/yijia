package com.yijia.shopping.controller.gov;

import com.alibaba.fastjson2.JSONObject;
import com.yijia.shopping.common.enums.ErrorCode;
import com.yijia.shopping.common.model.GovResult;
import com.yijia.shopping.entity.h5.mysql.Order;
import com.yijia.shopping.entity.h5.mysql.OrderItem;
import com.yijia.shopping.service.gov.GovOrderService;
import com.yijia.shopping.service.gov.GovTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 政府电子卖场订单接口 (7.2.x)
 * 提供给政府电子卖场调用的订单相关接口
 */
@RestController
@RequestMapping("/gov/api/order")
@RequiredArgsConstructor
@Tag(name = "政府对接-订单接口", description = "7.2.10/11/13/14 订单相关接口")
public class GovOrderController {

    private final GovTokenService govTokenService;
    private final GovOrderService govOrderService;
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 7.2.10 订单推送
     */
    @PostMapping("/push")
    @Operation(summary = "7.2.10 订单推送")
    public GovResult<Map<String, Object>> receiveOrder(
            @RequestParam String access_token,
            @RequestParam String orderData,
            @RequestParam String timestamp,
            @RequestParam String sign) {

        if (!govTokenService.validateToken(access_token)) {
            return GovResult.fail(ErrorCode.TOKEN_INVALID);
        }

        JSONObject orderJson = JSONObject.parseObject(orderData);
        String mallOrderId = orderJson.getString("mallOrderId");

        // 幂等处理
        Order existingOrder = govOrderService.getByMallOrderId(mallOrderId);
        if (existingOrder != null) {
            Map<String, Object> result = new HashMap<>();
            result.put("orderId", existingOrder.getOrderId());
            result.put("mallOrderId", existingOrder.getMallOrderId());
            result.put("status", existingOrder.getStatus());
            result.put("acceptTime", existingOrder.getCreateTime().format(DATETIME_FORMATTER));
            return GovResult.success(result);
        }

        Order order = govOrderService.receiveOrder(orderJson);

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.getOrderId());
        result.put("mallOrderId", order.getMallOrderId());
        result.put("status", order.getStatus());
        result.put("acceptTime", LocalDateTime.now().format(DATETIME_FORMATTER));
        return GovResult.success(result);
    }

    /**
     * 7.2.11 订单详情
     */
    @PostMapping("/detail")
    @Operation(summary = "7.2.11 订单详情")
    public GovResult<Map<String, Object>> getDetail(
            @RequestParam String access_token,
            @RequestParam(required = false) String orderId,
            @RequestParam(required = false) String mallOrderId,
            @RequestParam String timestamp,
            @RequestParam String sign) {

        if (!govTokenService.validateToken(access_token)) {
            return GovResult.fail(ErrorCode.TOKEN_INVALID);
        }

        Order order = orderId != null ? govOrderService.getByOrderId(orderId)
                : govOrderService.getByMallOrderId(mallOrderId);
        if (order == null) {
            return GovResult.fail(ErrorCode.ORDER_NOT_FOUND);
        }

        List<OrderItem> items = govOrderService.getOrderItems(order.getOrderId());

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.getOrderId());
        result.put("mallOrderId", order.getMallOrderId());
        result.put("status", order.getStatus());
        result.put("totalAmount", order.getTotalAmount());
        result.put("payAmount", order.getPayAmount());

        // 商品明细
        List<Map<String, Object>> itemList = new ArrayList<>();
        for (OrderItem item : items) {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("sku", item.getSku());
            itemMap.put("name", item.getName());
            itemMap.put("quantity", item.getQuantity());
            itemMap.put("price", item.getPrice());
            itemMap.put("amount", item.getAmount());
            itemList.add(itemMap);
        }
        result.put("items", itemList);

        return GovResult.success(result);
    }

    /**
     * 7.2.13 取消订单
     */
    @PostMapping("/cancel")
    @Operation(summary = "7.2.13 取消订单")
    public GovResult<Map<String, Object>> cancel(
            @RequestParam String access_token,
            @RequestParam String orderId,
            @RequestParam String mallOrderId,
            @RequestParam String reason,
            @RequestParam String timestamp,
            @RequestParam String sign) {

        if (!govTokenService.validateToken(access_token)) {
            return GovResult.fail(ErrorCode.TOKEN_INVALID);
        }

        Order order = govOrderService.getByOrderId(orderId);
        if (order == null) {
            return GovResult.fail(ErrorCode.ORDER_NOT_FOUND);
        }

        // 已发货订单不可取消
        if (order.getStatus() >= 3) {
            return GovResult.fail(ErrorCode.ORDER_SHIPPED);
        }

        boolean cancelled = govOrderService.cancelOrder(orderId, reason);

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("cancelled", cancelled);
        result.put("cancelTime", LocalDateTime.now().format(DATETIME_FORMATTER));
        return GovResult.success(result);
    }

    /**
     * 7.2.14 退货申请
     */
    @PostMapping("/return")
    @Operation(summary = "7.2.14 退货申请")
    public GovResult<Map<String, Object>> applyReturn(
            @RequestParam String access_token,
            @RequestParam String orderId,
            @RequestParam Integer returnType,
            @RequestParam String reason,
            @RequestParam String items,
            @RequestParam String timestamp,
            @RequestParam String sign) {

        if (!govTokenService.validateToken(access_token)) {
            return GovResult.fail(ErrorCode.TOKEN_INVALID);
        }

        Order order = govOrderService.getByOrderId(orderId);
        if (order == null) {
            return GovResult.fail(ErrorCode.ORDER_NOT_FOUND);
        }

        String returnId = govOrderService.createReturnRequest(orderId, returnType, reason, items);

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("returnId", returnId);
        result.put("status", "processing");
        result.put("applyTime", LocalDateTime.now().format(DATETIME_FORMATTER));
        return GovResult.success(result);
    }
}
