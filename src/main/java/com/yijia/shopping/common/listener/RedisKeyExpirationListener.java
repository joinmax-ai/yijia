package com.yijia.shopping.common.listener;

import com.yijia.shopping.service.h5.mongo.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

/**
 * Redis Key过期事件监听器
 * 用于处理验证码过期自动更新状态
 */
@Slf4j
@Component
public class RedisKeyExpirationListener extends KeyExpirationEventMessageListener {

    private SmsService smsService;

    private static final String SMS_RECORD_KEY_PREFIX = "sms:record:";

    public RedisKeyExpirationListener(RedisMessageListenerContainer listenerContainer) {
        super(listenerContainer);
    }

    @Autowired
    @Lazy
    public void setSmsService(SmsService smsService) {
        this.smsService = smsService;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String expiredKey = message.toString();

        // 处理短信记录过期
        if (expiredKey.startsWith(SMS_RECORD_KEY_PREFIX)) {
            String recordId = expiredKey.substring(SMS_RECORD_KEY_PREFIX.length());
            log.debug("短信验证码过期: {}", recordId);
            if (smsService != null) {
                smsService.markExpired(recordId);
            }
        }
    }
}
