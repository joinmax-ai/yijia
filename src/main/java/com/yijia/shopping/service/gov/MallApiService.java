package com.yijia.shopping.service.gov;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.yijia.shopping.common.util.SignUtils;
import cn.hutool.crypto.digest.DigestUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 政府卖场API客户端服务
 * 电商调用政府电子卖场的7.1.x接口
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallApiService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String MALL_TOKEN_KEY = "mall:api:token";
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Value("${mall.api.base-url:}")
    private String baseUrl;

    @Value("${mall.api.username:}")
    private String username;

    @Value("${mall.api.password:}")
    private String password;

    @Value("${mall.api.secret:}")
    private String secret;

    /**
     * 7.1.1 获取电子卖场访问令牌
     */
    public String getToken() {
        // 先从缓存获取
        String cachedToken = (String) redisTemplate.opsForValue().get(MALL_TOKEN_KEY);
        if (cachedToken != null) {
            return cachedToken;
        }

        // 请求新Token
        String url = baseUrl + "/api/auth/token";
        String timestamp = String.valueOf(System.currentTimeMillis());

        Map<String, String> params = new HashMap<>();
        params.put("username", username);
        params.put("password", DigestUtil.md5Hex(password));
        params.put("timestamp", timestamp);
        params.put("sign", SignUtils.generateSign(params, timestamp, secret));

        try {
            ResponseEntity<String> response = postForm(url, params);
            JSONObject json = JSON.parseObject(response.getBody());

            if (json.getBooleanValue("success")) {
                JSONObject result = json.getJSONObject("result");
                String token = result.getString("access_token");
                int expiresIn = result.getIntValue("expires_in");

                // 缓存Token，提前30分钟过期
                redisTemplate.opsForValue().set(MALL_TOKEN_KEY, token, expiresIn - 1800, TimeUnit.SECONDS);
                log.info("获取电子卖场Token成功");
                return token;
            } else {
                log.error("获取电子卖场Token失败: {}", json.getString("desc"));
            }
        } catch (Exception e) {
            log.error("调用电子卖场Token接口异常", e);
        }
        return null;
    }

    /**
     * 7.1.3 品目信息查询
     */
    public JSONObject getCategories(String parentCode) {
        String url = baseUrl + "/api/category/list";
        String token = getToken();
        if (token == null)
            return null;

        String timestamp = String.valueOf(System.currentTimeMillis());
        Map<String, String> params = new HashMap<>();
        params.put("access_token", token);
        if (parentCode != null) {
            params.put("parentCode", parentCode);
        }
        params.put("timestamp", timestamp);
        params.put("sign", SignUtils.generateSign(params, timestamp, secret));

        try {
            ResponseEntity<String> response = postForm(url, params);
            JSONObject json = JSON.parseObject(response.getBody());
            if (json.getBooleanValue("success")) {
                return json.getJSONObject("result");
            }
        } catch (Exception e) {
            log.error("查询品目信息异常", e);
        }
        return null;
    }

    /**
     * 7.1.6 地区信息查询
     */
    public JSONObject getRegions(String parentCode) {
        String url = baseUrl + "/api/region/list";
        String token = getToken();
        if (token == null)
            return null;

        String timestamp = String.valueOf(System.currentTimeMillis());
        Map<String, String> params = new HashMap<>();
        params.put("access_token", token);
        if (parentCode != null) {
            params.put("parentCode", parentCode);
        }
        params.put("timestamp", timestamp);
        params.put("sign", SignUtils.generateSign(params, timestamp, secret));

        try {
            ResponseEntity<String> response = postForm(url, params);
            JSONObject json = JSON.parseObject(response.getBody());
            if (json.getBooleanValue("success")) {
                return json.getJSONObject("result");
            }
        } catch (Exception e) {
            log.error("查询地区信息异常", e);
        }
        return null;
    }

    /**
     * 7.1.8 订单状态推送
     */
    public boolean notifyOrderStatus(String orderId, String mallOrderId, int status, String logistics) {
        String url = baseUrl + "/api/order/statusNotify";
        String token = getToken();
        if (token == null)
            return false;

        String timestamp = String.valueOf(System.currentTimeMillis());
        String statusTime = LocalDateTime.now().format(DATETIME_FORMATTER);

        Map<String, String> params = new HashMap<>();
        params.put("access_token", token);
        params.put("orderId", orderId);
        params.put("mallOrderId", mallOrderId);
        params.put("status", String.valueOf(status));
        params.put("statusTime", statusTime);
        if (logistics != null) {
            params.put("logistics", logistics);
        }
        params.put("timestamp", timestamp);
        params.put("sign", SignUtils.generateSign(params, timestamp, secret));

        try {
            ResponseEntity<String> response = postForm(url, params);
            JSONObject json = JSON.parseObject(response.getBody());
            boolean success = json.getBooleanValue("success");
            if (success) {
                log.info("订单状态推送成功: orderId={}, status={}", orderId, status);
            } else {
                log.error("订单状态推送失败: {}", json.getString("desc"));
            }
            return success;
        } catch (Exception e) {
            log.error("订单状态推送异常", e);
            return false;
        }
    }

    private ResponseEntity<String> postForm(String url, Map<String, String> params) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        params.forEach(formData::add);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(formData, headers);
        return restTemplate.exchange(url, HttpMethod.POST, request, String.class);
    }
}
