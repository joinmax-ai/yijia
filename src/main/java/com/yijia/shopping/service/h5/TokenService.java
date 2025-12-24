package com.yijia.shopping.service.h5;

import com.yijia.shopping.common.client.ApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Token服务
 */
@Service
@RequiredArgsConstructor
public class TokenService {

    private final ApiClient apiClient;
    private final RedisTemplate<String, Object> redisTemplate;
    private static final String TOKEN_PREFIX = "ec:token:";

    public String generateToken() {
        String token = UUID.randomUUID().toString().replace("-", "");
        int expireHours = apiClient.getTokenExpireHours();
        redisTemplate.opsForValue().set(TOKEN_PREFIX + token, "valid", expireHours, TimeUnit.HOURS);
        return token;
    }

    public boolean validateToken(String token) {
        if (token == null || token.isEmpty())
            return false;
        return redisTemplate.opsForValue().get(TOKEN_PREFIX + token) != null;
    }

    public int getExpiresIn() {
        return apiClient.getTokenExpireHours() * 3600;
    }
}
