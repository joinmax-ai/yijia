package com.yijia.shopping.common.client;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.yijia.shopping.common.util.SignUtils;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 电子卖场API客户端（调用7.1.x政府接口
 */
@Slf4j
@Component
public class ApiClient {

    private final RedisTemplate<String, Object> redisTemplate;
    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();

    @Value("${mall.api.base-url:}")
    private String baseUrl;

    @Value("${mall.api.username:}")
    private String username;

    @Value("${mall.api.password:}")
    private String password;

    @Value("${mall.api.secret:}")
    private String secret;

    @Value("${ecommerce.app-key:}")
    private String appKey;

    @Value("${ecommerce.app-secret:}")
    private String appSecret;

    @Value("${ecommerce.token-expire-hours:12}")
    private int tokenExpireHours;

    private static final String TOKEN_KEY = "mall:access_token";
    private static final MediaType FORM = MediaType.parse("application/x-www-form-urlencoded");

    public ApiClient(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // ==================== Getters for Config ====================

    public String getAppKey() {
        return appKey;
    }

    public String getAppSecret() {
        return appSecret;
    }

    public String getSecret() {
        return secret;
    }

    public int getTokenExpireHours() {
        return tokenExpireHours;
    }

    // ==================== 7.1.x 调用政府平台接口 ====================

    /**
     * 7.1.1 获取访问令牌
     */
    public String getAccessToken() {
        // 先从Redis获取
        Object cached = redisTemplate.opsForValue().get(TOKEN_KEY);
        if (cached != null) {
            return cached.toString();
        }

        // 请求新Token
        String timestamp = SignUtils.generateTimestamp();
        Map<String, String> params = new HashMap<>();
        params.put("username", username);
        params.put("password", password);

        String sign = SignUtils.generateSign(params, timestamp, secret);

        FormBody body = new FormBody.Builder()
                .add("username", username)
                .add("password", password)
                .add("timestamp", timestamp)
                .add("sign", sign)
                .build();

        try {
            String response = doPost("/api/auth/token", body);
            JSONObject json = JSON.parseObject(response);

            if (json.getBoolean("success")) {
                JSONObject result = json.getJSONObject("result");
                String token = result.getString("access_token");
                Integer expiresIn = result.getInteger("expires_in");

                // 缓存Token（提前30分钟过期
                redisTemplate.opsForValue().set(TOKEN_KEY, token, expiresIn - 1800, TimeUnit.SECONDS);
                return token;
            } else {
                log.error("获取Token失败: {}", json.getString("desc"));
                throw new RuntimeException("获取Token失败: " + json.getString("desc"));
            }
        } catch (IOException e) {
            log.error("获取Token异常", e);
            throw new RuntimeException("获取Token异常", e);
        }
    }

    /**
     * 7.1.3 获取品目信息
     */
    public JSONObject getCategoryList(String parentCode) {
        String token = getAccessToken();
        String timestamp = SignUtils.generateTimestamp();

        Map<String, String> params = new HashMap<>();
        params.put("access_token", token);
        if (parentCode != null) {
            params.put("parentCode", parentCode);
        }

        String sign = SignUtils.generateSign(params, timestamp, secret);

        FormBody.Builder builder = new FormBody.Builder()
                .add("access_token", token)
                .add("timestamp", timestamp)
                .add("sign", sign);
        if (parentCode != null) {
            builder.add("parentCode", parentCode);
        }

        try {
            String response = doPost("/api/category/list", builder.build());
            return JSON.parseObject(response);
        } catch (IOException e) {
            log.error("获取品目信息异常", e);
            throw new RuntimeException("获取品目信息异常", e);
        }
    }

    /**
     * 7.1.6 获取地区信息
     */
    public JSONObject getRegionList(String parentCode) {
        String token = getAccessToken();
        String timestamp = SignUtils.generateTimestamp();

        Map<String, String> params = new HashMap<>();
        params.put("access_token", token);
        if (parentCode != null) {
            params.put("parentCode", parentCode);
        }

        String sign = SignUtils.generateSign(params, timestamp, secret);

        FormBody.Builder builder = new FormBody.Builder()
                .add("access_token", token)
                .add("timestamp", timestamp)
                .add("sign", sign);
        if (parentCode != null) {
            builder.add("parentCode", parentCode);
        }

        try {
            String response = doPost("/api/region/list", builder.build());
            return JSON.parseObject(response);
        } catch (IOException e) {
            log.error("获取地区信息异常", e);
            throw new RuntimeException("获取地区信息异常", e);
        }
    }

    /**
     * 7.1.8 订单状态推送
     */
    public JSONObject pushOrderStatus(String orderId, String mallOrderId, Integer status,
            String statusTime, String logistics) {
        String token = getAccessToken();
        String timestamp = SignUtils.generateTimestamp();

        Map<String, String> params = new HashMap<>();
        params.put("access_token", token);
        params.put("orderId", orderId);
        params.put("mallOrderId", mallOrderId);
        params.put("status", String.valueOf(status));
        params.put("statusTime", statusTime);
        if (logistics != null) {
            params.put("logistics", logistics);
        }

        String sign = SignUtils.generateSign(params, timestamp, secret);

        FormBody.Builder builder = new FormBody.Builder()
                .add("access_token", token)
                .add("orderId", orderId)
                .add("mallOrderId", mallOrderId)
                .add("status", String.valueOf(status))
                .add("statusTime", statusTime)
                .add("timestamp", timestamp)
                .add("sign", sign);
        if (logistics != null) {
            builder.add("logistics", logistics);
        }

        try {
            String response = doPost("/api/order/statusNotify", builder.build());
            return JSON.parseObject(response);
        } catch (IOException e) {
            log.error("推送订单状态异常", e);
            throw new RuntimeException("推送订单状态异常", e);
        }
    }

    private String doPost(String path, RequestBody body) throws IOException {
        Request request = new Request.Builder()
                .url(baseUrl + path)
                .post(body)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("请求失败: " + response.code());
            }
            return response.body().string();
        }
    }
}
