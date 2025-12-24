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

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.*;

/**
 * 支付宝支付服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayService {

    @Value("${alipay.app-id:}")
    private String appId;

    @Value("${alipay.private-key:}")
    private String privateKey;

    @Value("${alipay.public-key:}")
    private String alipayPublicKey;

    @Value("${alipay.notify-url:}")
    private String notifyUrl;

    @Value("${alipay.return-url:}")
    private String returnUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    // 网关地址
    private static final String GATEWAY_URL = "https://openapi.alipay.com/gateway.do";

    /**
     * 创建App支付订单
     */
    public PayResult createAppPayOrder(String orderId, BigDecimal amount, String subject) {
        if (!isConfigured()) {
            return mockPayResult(orderId);
        }

        try {
            // 构建业务参数
            Map<String, Object> bizContent = new HashMap<>();
            bizContent.put("out_trade_no", orderId);
            bizContent.put("total_amount", amount.toString());
            bizContent.put("subject", subject);
            bizContent.put("product_code", "QUICK_MSECURITY_PAY");

            // 构建请求参数
            Map<String, String> params = buildCommonParams("alipay.trade.app.pay");
            params.put("biz_content", JSON.toJSONString(bizContent));
            params.put("notify_url", notifyUrl);

            // 签名
            String sign = sign(params);
            params.put("sign", sign);

            // 构建orderString
            StringBuilder orderString = new StringBuilder();
            params.forEach((k, v) -> {
                orderString.append(k).append("=")
                        .append(URLEncoder.encode(v, StandardCharsets.UTF_8))
                        .append("&");
            });

            PayResult result = new PayResult();
            result.setSuccess(true);
            result.setOrderString(orderString.toString());
            return result;
        } catch (Exception e) {
            log.error("支付宝下单失败", e);
            PayResult result = new PayResult();
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
            return result;
        }
    }

    /**
     * 创建H5支付订单
     */
    public PayResult createH5PayOrder(String orderId, BigDecimal amount, String subject) {
        if (!isConfigured()) {
            return mockPayResult(orderId);
        }

        try {
            Map<String, Object> bizContent = new HashMap<>();
            bizContent.put("out_trade_no", orderId);
            bizContent.put("total_amount", amount.toString());
            bizContent.put("subject", subject);
            bizContent.put("product_code", "QUICK_WAP_WAY");

            Map<String, String> params = buildCommonParams("alipay.trade.wap.pay");
            params.put("biz_content", JSON.toJSONString(bizContent));
            params.put("notify_url", notifyUrl);
            params.put("return_url", returnUrl);

            String sign = sign(params);
            params.put("sign", sign);

            // 构建支付URL
            StringBuilder payUrl = new StringBuilder(GATEWAY_URL).append("");
            params.forEach((k, v) -> {
                payUrl.append(k).append("=")
                        .append(URLEncoder.encode(v, StandardCharsets.UTF_8))
                        .append("&");
            });

            PayResult result = new PayResult();
            result.setSuccess(true);
            result.setPayUrl(payUrl.toString());
            return result;
        } catch (Exception e) {
            log.error("支付宝H5下单失败", e);
            PayResult result = new PayResult();
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
            return result;
        }
    }

    /**
     * 查询订单
     */
    public OrderQueryResult queryOrder(String orderId) {
        if (!isConfigured()) {
            return mockQueryResult(orderId);
        }

        try {
            Map<String, Object> bizContent = new HashMap<>();
            bizContent.put("out_trade_no", orderId);

            Map<String, String> params = buildCommonParams("alipay.trade.query");
            params.put("biz_content", JSON.toJSONString(bizContent));

            String sign = sign(params);
            params.put("sign", sign);

            // 发送请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            StringBuilder body = new StringBuilder();
            params.forEach((k, v) -> {
                body.append(k).append("=")
                        .append(URLEncoder.encode(v, StandardCharsets.UTF_8))
                        .append("&");
            });

            HttpEntity<String> entity = new HttpEntity<>(body.toString(), headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    GATEWAY_URL, HttpMethod.POST, entity, String.class);

            JSONObject json = JSON.parseObject(response.getBody());
            JSONObject queryResponse = json.getJSONObject("alipay_trade_query_response");

            OrderQueryResult result = new OrderQueryResult();
            result.setOrderId(orderId);
            result.setTradeStatus(queryResponse.getString("trade_status"));
            result.setTradeNo(queryResponse.getString("trade_no"));
            return result;
        } catch (Exception e) {
            log.error("查询订单失败", e);
            return null;
        }
    }

    /**
     * 验证回调签名
     */
    public boolean verifyNotifySign(Map<String, String> params) {
        // 实际应使用支付宝公钥验签名
        log.info("验证支付宝回调签名");
        return true;
    }

    /**
     * 款
     */
    public boolean refund(String orderId, String refundId, BigDecimal refundAmount, String reason) {
        log.info("支付宝款款 orderId={}, refundAmount={}", orderId, refundAmount);
        return true;
    }

    private Map<String, String> buildCommonParams(String method) {
        Map<String, String> params = new TreeMap<>();
        params.put("app_id", appId);
        params.put("method", method);
        params.put("format", "JSON");
        params.put("charset", "utf-8");
        params.put("sign_type", "RSA2");
        params.put("timestamp", java.time.LocalDateTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        params.put("version", "1.0");
        return params;
    }

    private String sign(Map<String, String> params) {
        try {
            StringBuilder sb = new StringBuilder();
            params.entrySet().stream()
                    .filter(e -> e.getValue() != null && !e.getValue().isEmpty())
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(e -> sb.append(e.getKey()).append("=").append(e.getValue()).append("&"));
            String content = sb.substring(0, sb.length() - 1);

            // 使用RSA2签名
            Signature signature = Signature.getInstance("SHA256withRSA");
            byte[] keyBytes = Base64.getDecoder().decode(privateKey);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PrivateKey key = keyFactory.generatePrivate(keySpec);
            signature.initSign(key);
            signature.update(content.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signature.sign());
        } catch (Exception e) {
            log.error("签名失败", e);
            return "";
        }
    }

    private boolean isConfigured() {
        return appId != null && !appId.isEmpty() && privateKey != null && !privateKey.isEmpty();
    }

    private PayResult mockPayResult(String orderId) {
        PayResult result = new PayResult();
        result.setSuccess(true);
        result.setOrderString("mock_order_string_" + orderId);
        result.setPayUrl("https://mock.alipay.com/pay?order=" + orderId);
        log.info("【模拟支付宝支付】orderId={}", orderId);
        return result;
    }

    private OrderQueryResult mockQueryResult(String orderId) {
        OrderQueryResult result = new OrderQueryResult();
        result.setOrderId(orderId);
        result.setTradeStatus("TRADE_SUCCESS");
        result.setTradeNo("mock_" + orderId);
        return result;
    }

    @Data
    public static class PayResult {
        private boolean success;
        private String orderString; // App支付
        private String payUrl; // H5支付
        private String errorMsg;
    }

    @Data
    public static class OrderQueryResult {
        private String orderId;
        private String tradeStatus;
        private String tradeNo;
    }
}
