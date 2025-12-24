package com.yijia.shopping.common.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

/**
 * 微信小程序服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatMiniService {

    @Value("${wechat.mini.app-id:}")
    private String appId;

    @Value("${wechat.mini.app-secret:}")
    private String appSecret;

    private final StringRedisTemplate redisTemplate;
    private final RestTemplate restTemplate = new RestTemplate();

    // 缓存key前缀
    private static final String SESSION_KEY_PREFIX = "wechat:session:";
    private static final long SESSION_EXPIRE_HOURS = 24; // session有效

    /**
     * 小程序登录"- code换取openid和session_key
     */
    public LoginResult login(String code) {
        if (!isConfigured()) {
            return mockLogin(code);
        }

        try {
            String url = String.format(
                    "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                    appId, appSecret, code);

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            JSONObject json = JSON.parseObject(response.getBody());

            if (json.containsKey("errcode") && json.getIntValue("errcode") != 0) {
                log.error("微信登录失败: {}", json.getString("errmsg"));
                LoginResult result = new LoginResult();
                result.setSuccess(false);
                result.setErrorMsg(json.getString("errmsg"));
                return result;
            }

            String openId = json.getString("openid");
            String sessionKey = json.getString("session_key");
            String unionId = json.getString("unionid");

            // 缓存session_key用于后续解密
            String cacheKey = SESSION_KEY_PREFIX + openId;
            redisTemplate.opsForValue().set(cacheKey, sessionKey, SESSION_EXPIRE_HOURS, TimeUnit.HOURS);

            LoginResult result = new LoginResult();
            result.setSuccess(true);
            result.setOpenId(openId);
            result.setUnionId(unionId);
            result.setSessionKey(sessionKey);
            return result;
        } catch (Exception e) {
            log.error("微信登录异常", e);
            LoginResult result = new LoginResult();
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
            return result;
        }
    }

    /**
     * 解密用户信息
     */
    public UserInfo decryptUserInfo(String openId, String encryptedData, String iv) {
        String sessionKey = getSessionKey(openId);
        if (sessionKey == null) {
            log.warn("session_key不存 {}", openId);
            return null;
        }

        try {
            String decrypted = decrypt(encryptedData, sessionKey, iv);
            JSONObject json = JSON.parseObject(decrypted);

            UserInfo userInfo = new UserInfo();
            userInfo.setOpenId(json.getString("openId"));
            userInfo.setUnionId(json.getString("unionId"));
            userInfo.setNickname(json.getString("nickName"));
            userInfo.setAvatar(json.getString("avatarUrl"));
            userInfo.setGender(json.getInteger("gender"));
            userInfo.setCountry(json.getString("country"));
            userInfo.setProvince(json.getString("province"));
            userInfo.setCity(json.getString("city"));
            return userInfo;
        } catch (Exception e) {
            log.error("解密用户信息失败", e);
            return null;
        }
    }

    /**
     * 解密手机号"
     */
    public String decryptPhoneNumber(String openId, String encryptedData, String iv) {
        String sessionKey = getSessionKey(openId);
        if (sessionKey == null) {
            log.warn("session_key不存 {}", openId);
            return null;
        }

        try {
            String decrypted = decrypt(encryptedData, sessionKey, iv);
            JSONObject json = JSON.parseObject(decrypted);
            return json.getString("phoneNumber");
        } catch (Exception e) {
            log.error("解密手机号失败", e);
            return null;
        }
    }

    /**
     * 发订阅消
     */
    public boolean sendSubscribeMessage(String openId, String templateId, String page, JSONObject data) {
        if (!isConfigured()) {
            log.info("【模拟订阅消息openId={}, templateId={}", openId, templateId);
            return true;
        }

        try {
            String accessToken = getAccessToken();
            String url = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=" + accessToken;

            JSONObject body = new JSONObject();
            body.put("touser", openId);
            body.put("template_id", templateId);
            body.put("page", page);
            body.put("data", data);
            body.put("miniprogram_state", "formal");

            ResponseEntity<String> response = restTemplate.postForEntity(url, body.toJSONString(), String.class);
            JSONObject result = JSON.parseObject(response.getBody());

            return result.getIntValue("errcode") == 0;
        } catch (Exception e) {
            log.error("发订阅消息失败", e);
            return false;
        }
    }

    /**
     * 获取access_token
     */
    private String getAccessToken() {
        String cacheKey = "wechat:access_token:" + appId;
        String token = redisTemplate.opsForValue().get(cacheKey);
        if (token != null) {
            return token;
        }

        String url = String.format(
                "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s",
                appId, appSecret);

        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        JSONObject json = JSON.parseObject(response.getBody());

        token = json.getString("access_token");
        int expiresIn = json.getIntValue("expires_in");

        // 缓存access_token，提分钟过期
        redisTemplate.opsForValue().set(cacheKey, token, expiresIn - 300, TimeUnit.SECONDS);

        return token;
    }

    /**
     * 获取缓存的session_key
     */
    private String getSessionKey(String openId) {
        String cacheKey = SESSION_KEY_PREFIX + openId;
        return redisTemplate.opsForValue().get(cacheKey);
    }

    /**
     * AES解密
     */
    private String decrypt(String encryptedData, String sessionKey, String iv) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(sessionKey);
        byte[] ivBytes = Base64.getDecoder().decode(iv);
        byte[] dataBytes = Base64.getDecoder().decode(encryptedData);

        SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

        byte[] decrypted = cipher.doFinal(dataBytes);
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    private boolean isConfigured() {
        return appId != null && !appId.isEmpty() && appSecret != null && !appSecret.isEmpty();
    }

    private LoginResult mockLogin(String code) {
        LoginResult result = new LoginResult();
        result.setSuccess(true);
        result.setOpenId("mock_openid_" + code);
        result.setSessionKey("mock_session_key");
        log.info("【模拟微信登录code={}", code);
        return result;
    }

    @Data
    public static class LoginResult {
        private boolean success;
        private String openId;
        private String unionId;
        private String sessionKey;
        private String errorMsg;
    }

    @Data
    public static class UserInfo {
        private String openId;
        private String unionId;
        private String nickname;
        private String avatar;
        private Integer gender;
        private String country;
        private String province;
        private String city;
    }
}
