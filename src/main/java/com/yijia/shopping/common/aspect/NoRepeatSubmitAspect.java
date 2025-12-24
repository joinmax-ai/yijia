package com.yijia.shopping.common.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.yijia.shopping.common.annotation.NoRepeatSubmit;
import com.yijia.shopping.common.enums.ErrorCode;
import com.yijia.shopping.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * 防重复提交切
 * 使用Redis实现现分布式锁，防止接口重复提
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class NoRepeatSubmitAspect {

    private final StringRedisTemplate redisTemplate;

    private static final String LOCK_PREFIX = "repeat_submit:";

    @Around("@annotation(noRepeatSubmit)")
    public Object around(ProceedingJoinPoint point, NoRepeatSubmit noRepeatSubmit) throws Throwable {
        String lockKey = buildLockKey(point, noRepeatSubmit);

        // 尝试获取
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, "1", noRepeatSubmit.lockTime(), TimeUnit.SECONDS);

        if (Boolean.FALSE.equals(success)) {
            log.warn("重复提交被拦 key: {}", lockKey);
            throw new BusinessException(ErrorCode.REPEAT_SUBMIT, noRepeatSubmit.message());
        }

        try {
            return point.proceed();
        } finally {
            // 请求完成后不立即删除锁，让锁自然过期
            // 这样可以在lockTime时间内防止重复提
        }
    }

    /**
     * 构建锁的key
     */
    private String buildLockKey(ProceedingJoinPoint point, NoRepeatSubmit noRepeatSubmit) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();

        StringBuilder keyBuilder = new StringBuilder(LOCK_PREFIX);

        // 添加key前缀或方法全限定
        if (StringUtils.hasText(noRepeatSubmit.keyPrefix())) {
            keyBuilder.append(noRepeatSubmit.keyPrefix());
        } else {
            keyBuilder.append(method.getDeclaringClass().getName())
                    .append(".")
                    .append(method.getName());
        }

        // 添加用户ID
        if (noRepeatSubmit.useUserId()) {
            try {
                if (StpUtil.isLogin()) {
                    keyBuilder.append(":").append(StpUtil.getLoginIdAsString());
                }
            } catch (Exception e) {
                // 忽略未登录情
            }
        }

        return keyBuilder.toString();
    }
}
