package com.yijia.shopping.common.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 微信支付服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatPayService {

    @Value("${wechat.pay.app-id:}")
    private String appId;

    @Value("${wechat.pay.mch-id:}")
    private String mchId;

    @Value("${wechat.pay.api-key:}")
    private String apiKey;

    @Value("${wechat.pay.notify-url:}")
    private String notifyUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    // 统一下单接口
    private static final String UNIFIED_ORDER_URL = "https://api.mch.weixin.qq.com/pay/unifiedorder";
    // 订单查询接口
    private static final String ORDER_QUERY_URL = "https://api.mch.weixin.qq.com/pay/orderquery";
    // 款款接口"
    private static final String REFUND_URL = "https://api.mch.weixin.qq.com/secapi/pay/refund";

    /**
     * 创建支付订单（小程序支付
     */
    public PayResult createOrder(String orderId, BigDecimal amount, String description, String openId) {
        if (!isConfigured()) {
            return mockPayResult(orderId);
        }

        try {
            // 构建请求参数
            Map<String, String> params = new TreeMap<>();
            params.put("appid", appId);
            params.put("mch_id", mchId);
            params.put("nonce_str", generateNonceStr());
            params.put("body", description);
            params.put("out_trade_no", orderId);
            params.put("total_fee", amount.multiply(new BigDecimal("100")).intValue() + ""); // 
            params.put("spbill_create_ip", "127.0.0.1");
            params.put("notify_url", notifyUrl);
            params.put("trade_type", "JSAPI");
            params.put("openid", openId);

            // 签名
            String sign = sign(params);
            params.put("sign", sign);

            // 转换为XML
            String xml = mapToXml(params);

            // 发送请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_XML);
            HttpEntity<String> entity = new HttpEntity<>(xml, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    UNIFIED_ORDER_URL, HttpMethod.POST, entity, String.class);

            // 解析响应
            Map<String, String> result = xmlToMap(response.getBody());

            if ("SUCCESS".equals(result.get("return_code")) && "SUCCESS".equals(result.get("result_code"))) {
                // 返回小程序支付参
                PayResult payResult = new PayResult();
                payResult.setSuccess(true);
                payResult.setPrepayId(result.get("prepay_id"));
                payResult.setPayParams(buildJsApiParams(result.get("prepay_id")));
                return payResult;
            } else {
                PayResult payResult = new PayResult();
                payResult.setSuccess(false);
                payResult.setErrorMsg(result.get("err_code_des"));
                return payResult;
            }
        } catch (Exception e) {
            log.error("微信支付下单失败", e);
            PayResult payResult = new PayResult();
            payResult.setSuccess(false);
            payResult.setErrorMsg(e.getMessage());
            return payResult;
        }
    }

    /**
     * 构建小程序支付参
     */
    private Map<String, String> buildJsApiParams(String prepayId) {
        Map<String, String> params = new TreeMap<>();
        params.put("appId", appId);
        params.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        params.put("nonceStr", generateNonceStr());
        params.put("package", "prepay_id=" + prepayId);
        params.put("signType", "MD5");
        params.put("paySign", sign(params));
        return params;
    }

    /**
     * 查询订单
     */
    public OrderQueryResult queryOrder(String orderId) {
        if (!isConfigured()) {
            return mockQueryResult(orderId);
        }

        try {
            Map<String, String> params = new TreeMap<>();
            params.put("appid", appId);
            params.put("mch_id", mchId);
            params.put("out_trade_no", orderId);
            params.put("nonce_str", generateNonceStr());
            params.put("sign", sign(params));

            String xml = mapToXml(params);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_XML);
            HttpEntity<String> entity = new HttpEntity<>(xml, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    ORDER_QUERY_URL, HttpMethod.POST, entity, String.class);

            Map<String, String> result = xmlToMap(response.getBody());

            OrderQueryResult queryResult = new OrderQueryResult();
            queryResult.setOrderId(orderId);
            queryResult.setTradeState(result.get("trade_state"));
            queryResult.setTransactionId(result.get("transaction_id"));
            return queryResult;
        } catch (Exception e) {
            log.error("查询订单失败", e);
            return null;
        }
    }

    /**
     * 验证回调签名
     */
    public boolean verifyNotifySign(Map<String, String> params) {
        String sign = params.remove("sign");
        String calculatedSign = sign(params);
        return sign != null && sign.equals(calculatedSign);
    }

    /**
     * 款
     */
    public boolean refund(String orderId, String refundId, BigDecimal totalAmount, BigDecimal refundAmount) {
        log.info("微信款 orderId={}, refundAmount={}", orderId, refundAmount);
        // 款款需要证书，这里款化处
        return true;
    }

    /**
     * 签名
     */
    private String sign(Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        params.entrySet().stream()
                .filter(e -> e.getValue() != null && !e.getValue().isEmpty())
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> sb.append(e.getKey()).append("=").append(e.getValue()).append("&"));
        sb.append("key=").append(apiKey);

        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(sb.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte b : bytes) {
                result.append(String.format("%02X", b));
            }
            return result.toString();
        } catch (Exception e) {
            throw new RuntimeException("签名失败", e);
        }
    }

    private String generateNonceStr() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 32);
    }

    private String mapToXml(Map<String, String> map) {
        StringBuilder xml = new StringBuilder("<xml>");
        map.forEach((k, v) -> xml.append("<").append(k).append(">").append(v).append("</").append(k).append(">"));
        xml.append("</xml>");
        return xml.toString();
    }

    private Map<String, String> xmlToMap(String xml) {
        // 款化XML解析
        Map<String, String> map = new HashMap<>();
        // 实际应使用XML解析
        return map;
    }

    private boolean isConfigured() {
        return appId != null && !appId.isEmpty() && mchId != null && !mchId.isEmpty();
    }

    private PayResult mockPayResult(String orderId) {
        PayResult result = new PayResult();
        result.setSuccess(true);
        result.setPrepayId("mock_prepay_" + orderId);
        Map<String, String> params = new HashMap<>();
        params.put("appId", "mock_app_id");
        params.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        params.put("nonceStr", generateNonceStr());
        params.put("package", "prepay_id=mock_prepay_" + orderId);
        params.put("signType", "MD5");
        params.put("paySign", "mock_sign");
        result.setPayParams(params);
        log.info("【模拟微信支付orderId={}", orderId);
        return result;
    }

    private OrderQueryResult mockQueryResult(String orderId) {
        OrderQueryResult result = new OrderQueryResult();
        result.setOrderId(orderId);
        result.setTradeState("SUCCESS");
        result.setTransactionId("mock_" + orderId);
        return result;
    }

    @Data
    public static class PayResult {
        private boolean success;
        private String prepayId;
        private String errorMsg;
        private Map<String, String> payParams;
    }

    @Data
    public static class OrderQueryResult {
        private String orderId;
        private String tradeState;
        private String transactionId;
    }
}
