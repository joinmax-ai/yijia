package com.yijia.shopping.common.aspect;

import com.yijia.shopping.common.security.StpMemberUtil;
import com.yijia.shopping.common.security.StpAdminUtil;
import com.yijia.shopping.common.annotation.NoRepeatSubmit;
import com.yijia.shopping.common.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;

/**
 * 防重复提交切
 * 使用Redis实现现分布式锁，防止接口重复提
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class NoRepeatSubmitAspect {

    private final RedisUtil redisUtil;

    private static final String LOCK_PREFIX = "repeat_submit:";

    @Around("@annotation(noRepeatSubmit)")
    public Object around(ProceedingJoinPoint point, NoRepeatSubmit noRepeatSubmit) throws Throwable {
        String lockKey = buildLockKey(point, noRepeatSubmit);

        // 尝试获取
        boolean success = redisUtil.setIfAbsent(lockKey, "1", noRepeatSubmit.lockTime());

        if (!success) {
            log.warn("重复提交被拦 key: {}", lockKey);
            throw new RuntimeException(noRepeatSubmit.message());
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
                if (com.yijia.shopping.common.security.StpAdminUtil.isLogin()) {
                    keyBuilder.append(":admin:").append(com.yijia.shopping.common.security.StpAdminUtil.getLoginIdAsString());
                } else if (StpMemberUtil.isLogin()) {
                    keyBuilder.append(":member:").append(StpMemberUtil.getLoginIdAsString());
                }
            } catch (Exception e) {
                // 忽略未登录情况
            }
        }

        return keyBuilder.toString();
    }
}
