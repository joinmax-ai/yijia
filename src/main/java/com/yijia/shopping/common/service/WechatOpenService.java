package com.yijia.shopping.common.service;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 微信款放平台服务（网页扫码登录
 */
@Slf4j
@Service
public class WechatOpenService {

    @Value("${wechat.open.app-id:}")
    private String appId;

    @Value("${wechat.open.app-secret:}")
    private String appSecret;

    @Value("${wechat.open.redirect-uri:}")
    private String redirectUri;

    private final StringRedisTemplate redisTemplate;

    private static final String STATE_KEY = "wechat:login:state:";
    private static final int STATE_EXPIRE_SECONDS = 300; // 5分钟

    public WechatOpenService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 生成微信扫码登录URL
     * 
     * @return 登录URL，前端跳转或嵌入二维
     */
    public Map<String, String> getLoginUrl() {
        // 生成防CSRF的state
        String state = UUID.randomUUID().toString().replace("-", "");
        redisTemplate.opsForValue().set(STATE_KEY + state, "pending", STATE_EXPIRE_SECONDS, TimeUnit.SECONDS);

        String url = "https://open.weixin.qq.com/connect/qrconnect" +
                "appid=" + appId +
                "&redirect_uri=" + URLEncoder.encode(redirectUri, StandardCharsets.UTF_8) +
                "&response_type=code" +
                "&scope=snsapi_login" +
                "&state=" + state +
                "#wechat_redirect";

        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("state", state);
        return result;
    }

    /**
     * 验证state是否有效
     */
    public boolean verifyState(String state) {
        String value = redisTemplate.opsForValue().get(STATE_KEY + state);
        if (value != null) {
            redisTemplate.delete(STATE_KEY + state);
            return true;
        }
        return false;
    }

    /**
     * 用code换取access_token
     */
    public JSONObject getAccessToken(String code) {
        String url = "https://api.weixin.qq.com/sns/oauth2/access_token" +
                "appid=" + appId +
                "&secret=" + appSecret +
                "&code=" + code +
                "&grant_type=authorization_code";

        try {
            String response = HttpUtil.get(url);
            log.info("微信获取access_token响应: {}", response);
            return JSON.parseObject(response);
        } catch (Exception e) {
            log.error("获取微信access_token失败", e);
            return null;
        }
    }

    /**
     * 获取用户信息
     */
    public JSONObject getUserInfo(String accessToken, String openId) {
        String url = "https://api.weixin.qq.com/sns/userinfo" +
                "access_token=" + accessToken +
                "&openid=" + openId +
                "&lang=zh_CN";

        try {
            String response = HttpUtil.get(url);
            log.info("微信获取用户信息响应: {}", response);
            return JSON.parseObject(response);
        } catch (Exception e) {
            log.error("获取微信用户信息失败", e);
            return null;
        }
    }

    /**
     * 刷新access_token
     */
    public JSONObject refreshToken(String refreshToken) {
        String url = "https://api.weixin.qq.com/sns/oauth2/refresh_token" +
                "appid=" + appId +
                "&grant_type=refresh_token" +
                "&refresh_token=" + refreshToken;

        try {
            String response = HttpUtil.get(url);
            return JSON.parseObject(response);
        } catch (Exception e) {
            log.error("刷新微信access_token失败", e);
            return null;
        }
    }

    /**
     * 款验access_token是否有效
     */
    public boolean checkAccessToken(String accessToken, String openId) {
        String url = "https://api.weixin.qq.com/sns/auth" +
                "access_token=" + accessToken +
                "&openid=" + openId;

        try {
            String response = HttpUtil.get(url);
            JSONObject json = JSON.parseObject(response);
            return json.getIntValue("errcode") == 0;
        } catch (Exception e) {
            return false;
        }
    }
}
