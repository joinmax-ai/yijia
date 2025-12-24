package com.yijia.shopping.service.gov;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 政府对接Token服务
 * 管理电商平台提供给政府电子卖场的访问令牌
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GovTokenService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String GOV_TOKEN_PREFIX = "gov:token:";
    private static final int TOKEN_EXPIRE_HOURS = 12; // 12小时有效期

    @Value("${ecommerce.app-key:}")
    private String appKey;

    @Value("${ecommerce.app-secret:}")
    private String appSecret;

    /**
     * 验证政府平台的appKey和appSecret
     */
    public boolean validateCredentials(String appKey, String appSecret) {
        if (appKey == null || appSecret == null) {
            return false;
        }
        return appKey.equals(this.appKey) && appSecret.equals(this.appSecret);
    }

    /**
     * 生成政府平台访问令牌
     */
    public String generateGovToken(String appKey) {
        String token = "gov_" + UUID.randomUUID().toString().replace("-", "");
        redisTemplate.opsForValue().set(GOV_TOKEN_PREFIX + token, appKey, TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);
        log.info("生成政府平台访问令牌: appKey={}", appKey);
        return token;
    }

    /**
     * 验证政府平台访问令牌
     */
    public boolean validateToken(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        return redisTemplate.opsForValue().get(GOV_TOKEN_PREFIX + token) != null;
    }

    /**
     * 获取令牌过期时间（秒）
     */
    public int getExpiresIn() {
        return TOKEN_EXPIRE_HOURS * 3600;
    }
}
