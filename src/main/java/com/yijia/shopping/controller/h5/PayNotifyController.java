package com.yijia.shopping.controller.h5;

import cn.hutool.core.util.XmlUtil;
import com.yijia.shopping.common.service.AlipayService;
import com.yijia.shopping.common.service.MessageService;
import com.yijia.shopping.common.service.WechatPayService;
import com.yijia.shopping.dao.h5.OrderDao;
import com.yijia.shopping.dao.h5.OrderItemDao;
import com.yijia.shopping.dao.h5.ProductSkuDao;
import com.yijia.shopping.entity.h5.Order;
import com.yijia.shopping.entity.h5.OrderItem;
import com.yijia.shopping.entity.admin.ProductSku;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 支付回调控制器
 * 处理微信/支付宝支付成功失败退款回调
 */
@Slf4j
@RestController
@RequestMapping("/pay/notify")
@RequiredArgsConstructor
public class PayNotifyController {

    private final WechatPayService wechatPayService;
    private final AlipayService alipayService;
    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;
    private final ProductSkuDao productSkuDao;
    private final MessageService messageService;
    private final StringRedisTemplate redisTemplate;

    private static final String STOCK_KEY = "product:stock:";

    // ==================== 微信支付回调 ====================

    /**
     * 微信支付成功回调
     */
    @PostMapping("/wechat")
    public String wechatNotify(HttpServletRequest request) {
        log.info("收到微信支付回调");

        try {
            String xml = readRequestBody(request);
            log.info("微信回调内容: {}", xml);

            // 解析XML并验签
            Map<String, Object> params = XmlUtil.xmlToMap(xml);
            Map<String, String> strParams = new HashMap<>();
            params.forEach((k, v) -> strParams.put(k, v != null ? v.toString() : ""));

            if (!wechatPayService.verifyNotifySign(strParams)) {
                log.warn("微信支付回调签名验证失败");
                return failXml("签名验证失败");
            }

            String returnCode = strParams.get("return_code");
            String resultCode = strParams.get("result_code");
            String orderId = strParams.get("out_trade_no");
            String transactionId = strParams.get("transaction_id");

            if ("SUCCESS".equals(returnCode) && "SUCCESS".equals(resultCode)) {
                handlePaySuccess(orderId, transactionId, "wechat");
            } else {
                String errCode = strParams.get("err_code");
                String errMsg = strParams.get("err_code_des");
                handlePayFailed(orderId, errCode, errMsg);
            }

            return successXml();
        } catch (Exception e) {
            log.error("处理微信回调异常", e);
            return failXml(e.getMessage());
        }
    }

    /**
     * 微信退款回调
     */
    @PostMapping("/wechat/refund")
    public String wechatRefundNotify(HttpServletRequest request) {
        log.info("收到微信退款回调");

        try {
            String xml = readRequestBody(request);
            log.info("微信退款回调内容: {}", xml);

            Map<String, Object> params = XmlUtil.xmlToMap(xml);
            Map<String, String> strParams = new HashMap<>();
            params.forEach((k, v) -> strParams.put(k, v != null ? v.toString() : ""));

            String returnCode = strParams.get("return_code");
            if ("SUCCESS".equals(returnCode)) {
                String orderId = strParams.get("out_trade_no");
                String refundId = strParams.get("refund_id");
                String refundStatus = strParams.get("refund_status");

                if ("SUCCESS".equals(refundStatus)) {
                    handleRefundSuccess(orderId, refundId);
                } else {
                    handleRefundFailed(orderId, refundStatus);
                }
            }

            return successXml();
        } catch (Exception e) {
            log.error("处理微信退款回调异常", e);
            return failXml(e.getMessage());
        }
    }

    // ==================== 支付宝回调 ====================

    /**
     * 支付宝支付回调
     */
    @PostMapping("/alipay")
    public String alipayNotify(HttpServletRequest request) {
        log.info("收到支付宝支付回调");

        try {
            Map<String, String> params = getRequestParams(request);
            log.info("支付宝回调参数: {}", params);

            if (!alipayService.verifyNotifySign(params)) {
                log.warn("支付宝支付回调签名验证失败");
                return "fail";
            }

            String tradeStatus = params.get("trade_status");
            String orderId = params.get("out_trade_no");
            String tradeNo = params.get("trade_no");

            switch (tradeStatus) {
                case "TRADE_SUCCESS":
                case "TRADE_FINISHED":
                    handlePaySuccess(orderId, tradeNo, "alipay");
                    break;
                case "TRADE_CLOSED":
                    handleTradeClosed(orderId);
                    break;
                case "WAIT_BUYER_PAY":
                    log.info("订单等待支付: {}", orderId);
                    break;
                default:
                    log.warn("未知的交易状态: {}", tradeStatus);
            }

            return "success";
        } catch (Exception e) {
            log.error("处理支付宝回调异常", e);
            return "fail";
        }
    }

    /**
     * 支付宝退款回调
     */
    @PostMapping("/alipay/refund")
    public String alipayRefundNotify(HttpServletRequest request) {
        log.info("收到支付宝退款回调");

        try {
            Map<String, String> params = getRequestParams(request);
            log.info("支付宝退款回调参数: {}", params);

            if (!alipayService.verifyNotifySign(params)) {
                log.warn("支付宝退款回调签名验证失败");
                return "fail";
            }

            String orderId = params.get("out_trade_no");
            String refundStatus = params.get("refund_status");

            if ("REFUND_SUCCESS".equals(refundStatus)) {
                handleRefundSuccess(orderId, params.get("out_request_no"));
            } else {
                handleRefundFailed(orderId, refundStatus);
            }

            return "success";
        } catch (Exception e) {
            log.error("处理支付宝退款回调异常", e);
            return "fail";
        }
    }

    // ==================== 核心业务处理 ====================

    private void handlePaySuccess(String orderId, String transactionId, String payMethod) {
        Order order = orderDao.selectById(orderId);
        if (order == null) {
            log.warn("订单不存在: {}", orderId);
            return;
        }

        if (order.getStatus() != 0) {
            log.info("订单已处理: orderId={}, status={}", orderId, order.getStatus());
            return;
        }

        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        order.setPayMethod(payMethod);
        order.setTransactionId(transactionId);
        orderDao.updateById(order);

        deductDatabaseStock(orderId);

        messageService.sendOrderNotification(
                order.getMemberId(),
                orderId,
                "支付成功",
                "您的订单已支付成功，商家正在处理中");

        log.info("订单支付成功: orderId={}, transactionId={}, payMethod={}", orderId, transactionId, payMethod);
    }

    private void handlePayFailed(String orderId, String errCode, String errMsg) {
        log.warn("订单支付失败: orderId={}, errCode={}, errMsg={}", orderId, errCode, errMsg);

        Order order = orderDao.selectById(orderId);
        if (order == null || order.getStatus() != 0) {
            return;
        }

        restoreStock(orderId);

        order.setStatus(-1);
        order.setRemark("支付失败: " + errMsg);
        orderDao.updateById(order);

        messageService.sendOrderNotification(
                order.getMemberId(),
                orderId,
                "支付失败",
                "您的订单支付失败，原因：" + errMsg);
    }

    private void handleTradeClosed(String orderId) {
        log.info("交易关闭: orderId={}", orderId);

        Order order = orderDao.selectById(orderId);
        if (order == null) {
            return;
        }

        if (order.getStatus() == 0) {
            restoreStock(orderId);
            order.setStatus(-1);
            order.setRemark("超时未支付，自动关闭");
            orderDao.updateById(order);

            messageService.sendOrderNotification(
                    order.getMemberId(),
                    orderId,
                    "订单已关闭",
                    "您的订单因超时未支付已自动关闭");
        }
    }

    private void handleRefundSuccess(String orderId, String refundId) {
        log.info("退款成功: orderId={}, refundId={}", orderId, refundId);

        Order order = orderDao.selectById(orderId);
        if (order == null) {
            return;
        }

        restoreStock(orderId);

        order.setStatus(6);
        order.setRefundTime(LocalDateTime.now());
        orderDao.updateById(order);

        messageService.sendOrderNotification(
                order.getMemberId(),
                orderId,
                "退款成功",
                "您的订单退款已到账，请查收");
    }

    private void handleRefundFailed(String orderId, String reason) {
        log.warn("退款失败: orderId={}, reason={}", orderId, reason);

        Order order = orderDao.selectById(orderId);
        if (order != null) {
            messageService.sendOrderNotification(
                    order.getMemberId(),
                    orderId,
                    "退款失败",
                    "退款处理失败，原因：" + reason + "，请联系客服");
        }
    }

    // ==================== 库存处理 ====================

    private void deductDatabaseStock(String orderId) {
        List<OrderItem> items = orderItemDao.selectByOrderId(orderId);
        for (OrderItem item : items) {
            ProductSku sku = productSkuDao.selectById(item.getSku());
            if (sku != null) {
                sku.setStock(sku.getStock() - item.getQuantity());
                sku.setSales(sku.getSales() + item.getQuantity());
                productSkuDao.updateById(sku);
            }
        }
        log.info("数据库库存扣减完成: orderId={}", orderId);
    }

    private void restoreStock(String orderId) {
        List<OrderItem> items = orderItemDao.selectByOrderId(orderId);
        for (OrderItem item : items) {
            String stockKey = STOCK_KEY + item.getSku();
            redisTemplate.opsForValue().increment(stockKey, item.getQuantity());

            ProductSku sku = productSkuDao.selectById(item.getSku());
            if (sku != null) {
                sku.setStock(sku.getStock() + item.getQuantity());
                sku.setSales(Math.max(0, sku.getSales() - item.getQuantity()));
                productSkuDao.updateById(sku);
            }
        }
        log.info("库存恢复完成: orderId={}", orderId);
    }

    // ==================== 工具方法 ====================

    private String readRequestBody(HttpServletRequest request) throws Exception {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }

    private Map<String, String> getRequestParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        Enumeration<String> paramNames = request.getParameterNames();
        while (paramNames.hasMoreElements()) {
            String name = paramNames.nextElement();
            params.put(name, request.getParameter(name));
        }
        return params;
    }

    private String successXml() {
        return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
    }

    private String failXml(String msg) {
        return "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[" + msg + "]]></return_msg></xml>";
    }
}
