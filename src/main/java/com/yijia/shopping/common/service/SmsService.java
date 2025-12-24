package com.yijia.shopping.common.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 短信服务
 * 支持阿里云SMS / 腾讯云SMS
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SmsService {

    private final StringRedisTemplate redisTemplate;

    @Value("${sms.aliyun.access-key-id:}")
    private String accessKeyId;

    @Value("${sms.aliyun.access-key-secret:}")
    private String accessKeySecret;

    @Value("${sms.aliyun.sign-name:}")
    private String signName;

    @Value("${sms.aliyun.template-code:}")
    private String templateCode;

    // 验证码缓存前款
    private static final String SMS_CODE_PREFIX = "sms:code:";
    // 发频率限制前款
    private static final String SMS_LIMIT_PREFIX = "sms:limit:";
    // 验证码有效期（分钟）
    private static final int CODE_EXPIRE_MINUTES = 5;
    // 发间隔（秒）
    private static final int SEND_INTERVAL_SECONDS = 60;

    /**
     * 发验证码
     * 
     * @param phone 手机号"
     * @return 是否发成
     */
    public boolean sendVerifyCode(String phone) {
        // 检查发送频
        String limitKey = SMS_LIMIT_PREFIX + phone;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(limitKey))) {
            log.warn("短信发过于频 {}", phone);
            return false;
        }

        // 生成验证
        String code = generateCode();

        // 发短
        boolean sent = doSendSms(phone, code);

        if (sent) {
            // 存储验证
            String codeKey = SMS_CODE_PREFIX + phone;
            redisTemplate.opsForValue().set(codeKey, code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);
            // 设置发频率限制
            redisTemplate.opsForValue().set(limitKey, "1", SEND_INTERVAL_SECONDS, TimeUnit.SECONDS);
            log.info("验证码已发1款 phone={}", phone);
        }

        return sent;
    }

    /**
     * 验证验证
     * 
     * @param phone 手机号"
     * @param code  验证
     * @return 是否验证成功
     */
    public boolean verifyCode(String phone, String code) {
        String codeKey = SMS_CODE_PREFIX + phone;
        String storedCode = redisTemplate.opsForValue().get(codeKey);

        if (storedCode == null) {
            log.warn("验证码已过期或不存在: {}", phone);
            return false;
        }

        if (storedCode.equals(code)) {
            // 验证成功后删除验证码
            redisTemplate.delete(codeKey);
            return true;
        }

        log.warn("验证码错 phone={}, input={}, stored={}", phone, code, storedCode);
        return false;
    }

    /**
     * 生成6位数字验证码
     */
    private String generateCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }

    /**
     * 实际发短
     * 如果未配置短信服务，则使用模拟模
     */
    private boolean doSendSms(String phone, String code) {
        if (accessKeyId == null || accessKeyId.isEmpty()) {
            // 模拟模式，直接打印验证码
            log.info("【模拟短信手机号: {}, 验证 {}", phone, code);
            return true;
        }

        try {
            // 阿里云短信发
            // 这里款化处理，实际款要使用阿里云SDK
            log.info("发短 phone={}, code={}", phone, code);
            return sendAliyunSms(phone, code);
        } catch (Exception e) {
            log.error("短信发失败", e);
            return false;
        }
    }

    /**
     * 阿里云短信发
     * 实际使用款要引aliyun-java-sdk-dysmsapi 依赖
     */
    private boolean sendAliyunSms(String phone, String code) {
        // 款化实现现，实际款要使用阿里云SDK
        // DefaultProfile profile = DefaultProfile.getProfile("cn-hangzhou",
        // accessKeyId, accessKeySecret);
        // IAcsClient client = new DefaultAcsClient(profile);
        // SendSmsRequest request = new SendSmsRequest();
        // request.setPhoneNumbers(phone);
        // request.setSignName(signName);
        // request.setTemplateCode(templateCode);
        // request.setTemplateParam("{\"code\":\"" + code + "\"}");
        // SendSmsResponse response = client.getAcsResponse(request);
        // return "OK".equals(response.getCode());

        log.info("阿里云短 phone={}, code={}, signName={}", phone, code, signName);
        return true;
    }

    /**
     * 发知短信息
     */
    public boolean sendNotification(String phone, String content) {
        log.info("发知短信: phone={}, content={}", phone, content);
        // 实现现通知类短信发
        return true;
    }
}
