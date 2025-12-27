package com.yijia.shopping.service.h5;

import com.yijia.shopping.common.client.ApiClient;
import com.yijia.shopping.common.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Token服务
 */
@Service
@RequiredArgsConstructor
public class TokenService {

    private final ApiClient apiClient;
    private final RedisUtil redisUtil;
    private static final String TOKEN_PREFIX = "ec:token:";

    public String generateToken() {
        String token = UUID.randomUUID().toString().replace("-", "");
        int expireHours = apiClient.getTokenExpireHours();
        redisUtil.set(TOKEN_PREFIX + token, "valid", expireHours * 3600L);
        return token;
    }

    public boolean validateToken(String token) {
        if (token == null || token.isEmpty())
            return false;
        return redisUtil.get(TOKEN_PREFIX + token) != null;
    }

    public int getExpiresIn() {
        return apiClient.getTokenExpireHours() * 3600;
    }
}

