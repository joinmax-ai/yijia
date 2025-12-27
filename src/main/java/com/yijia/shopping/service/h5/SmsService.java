package com.yijia.shopping.service.h5;

import com.yijia.shopping.entity.common.SiteConfig;
import com.yijia.shopping.entity.mongo.SmsRecordDoc;
import com.yijia.shopping.service.admin.SiteConfigCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 短信服务（模拟）
 * 不实际发送短信，仅保存到MongoDB
 * 使用Redis实现验证码过期自动更新状态
 * 验证码有效期和发送间隔从系统配置读取
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SmsService {

    private final MongoTemplate mongoTemplate;
    private final StringRedisTemplate redisTemplate;
    private final SiteConfigCacheService siteConfigCacheService;

    // 短信类型
    public static final int TYPE_REGISTER = 1;
    public static final int TYPE_LOGIN = 2;
    public static final int TYPE_BIND_PHONE = 3;
    public static final int TYPE_RESET_PASSWORD = 4;

    // 状态
    public static final int STATUS_PENDING = 0;
    public static final int STATUS_VERIFIED = 1;
    public static final int STATUS_EXPIRED = 2;

    // Redis key前缀
    private static final String SMS_CODE_KEY_PREFIX = "sms:code:";
    private static final String SMS_RECORD_KEY_PREFIX = "sms:record:";

    // 默认值
    private static final int DEFAULT_CODE_EXPIRE_SECONDS = 300; // 5分钟
    private static final int DEFAULT_CODE_INTERVAL_SECONDS = 60; // 1分钟

    /**
     * 获取验证码有效期（秒）
     */
    private int getCodeExpireSeconds() {
        SiteConfig config = siteConfigCacheService.getSiteConfig();
        return config.getSmsCodeExpireSeconds() != null ? config.getSmsCodeExpireSeconds()
                : DEFAULT_CODE_EXPIRE_SECONDS;
    }

    /**
     * 获取验证码发送间隔（秒）
     */
    private int getCodeIntervalSeconds() {
        SiteConfig config = siteConfigCacheService.getSiteConfig();
        return config.getSmsCodeIntervalSeconds() != null ? config.getSmsCodeIntervalSeconds()
                : DEFAULT_CODE_INTERVAL_SECONDS;
    }

    /**
     * 发送验证码（模拟）
     */
    public String sendCode(String phone, Integer type, Long memberId, String ip) {
        int expireSeconds = getCodeExpireSeconds();

        // 生成6位验证码
        String code = generateCode();

        // 构建短信内容
        String content = buildContent(code, type, expireSeconds);

        // 保存记录到MongoDB
        SmsRecordDoc record = new SmsRecordDoc();
        record.setPhone(phone);
        record.setCode(code);
        record.setType(type);
        record.setContent(content);
        record.setStatus(STATUS_PENDING);
        record.setMemberId(memberId);
        record.setIp(ip);
        record.setCreateTime(LocalDateTime.now());
        record.setExpireTime(LocalDateTime.now().plusSeconds(expireSeconds));

        mongoTemplate.save(record);

        // 保存验证码到Redis，用于快速验证
        String codeKey = SMS_CODE_KEY_PREFIX + phone + ":" + type;
        redisTemplate.opsForValue().set(codeKey, code, expireSeconds, TimeUnit.SECONDS);

        // 保存记录ID到Redis，过期时自动触发状态更新
        String recordKey = SMS_RECORD_KEY_PREFIX + record.getId();
        redisTemplate.opsForValue().set(recordKey, record.getId(), expireSeconds, TimeUnit.SECONDS);

        log.info("【模拟短信】手机号: {}, 验证码: {}, 有效期: {}秒", phone, code, expireSeconds);

        return code;
    }

    /**
     * 验证验证码
     */
    public boolean verifyCode(String phone, String code, Integer type) {
        // 先从Redis验证（快速）
        String codeKey = SMS_CODE_KEY_PREFIX + phone + ":" + type;
        String savedCode = redisTemplate.opsForValue().get(codeKey);

        if (savedCode != null && savedCode.equals(code)) {
            // 验证成功，删除Redis中的验证码
            redisTemplate.delete(codeKey);

            // 更新MongoDB中的状态
            Query query = new Query(Criteria.where("phone").is(phone)
                    .and("code").is(code)
                    .and("type").is(type)
                    .and("status").is(STATUS_PENDING));

            Update update = new Update()
                    .set("status", STATUS_VERIFIED)
                    .set("verifyTime", LocalDateTime.now());
            mongoTemplate.updateFirst(query, update, SmsRecordDoc.class);

            return true;
        }

        // Redis中没有，可能已过期或不存在
        return false;
    }

    /**
     * 检查发送频率限制
     */
    public boolean canSend(String phone) {
        int intervalSeconds = getCodeIntervalSeconds();
        LocalDateTime intervalAgo = LocalDateTime.now().minusSeconds(intervalSeconds);
        Query query = new Query(Criteria.where("phone").is(phone)
                .and("createTime").gt(intervalAgo));

        return !mongoTemplate.exists(query, SmsRecordDoc.class);
    }

    /**
     * 标记过期的验证码（由定时任务或Redis过期监听调用）
     */
    public void markExpired(String recordId) {
        Query query = new Query(Criteria.where("id").is(recordId)
                .and("status").is(STATUS_PENDING));

        Update update = new Update().set("status", STATUS_EXPIRED);
        mongoTemplate.updateFirst(query, update, SmsRecordDoc.class);

        log.debug("验证码记录已过期: {}", recordId);
    }

    /**
     * 批量标记过期的验证码（定时任务备用方案）
     */
    public void markExpiredBatch() {
        Query query = new Query(Criteria.where("status").is(STATUS_PENDING)
                .and("expireTime").lt(LocalDateTime.now()));

        Update update = new Update().set("status", STATUS_EXPIRED);
        mongoTemplate.updateMulti(query, update, SmsRecordDoc.class);
    }

    /**
     * 获取短信记录列表（管理端）
     */
    public List<SmsRecordDoc> getRecords(String phone, Integer type, int limit) {
        Query query = new Query();

        if (phone != null && !phone.isEmpty()) {
            query.addCriteria(Criteria.where("phone").regex(phone));
        }
        if (type != null) {
            query.addCriteria(Criteria.where("type").is(type));
        }

        query.with(Sort.by(Sort.Direction.DESC, "createTime"));
        query.limit(limit);

        return mongoTemplate.find(query, SmsRecordDoc.class);
    }

    /**
     * 生成验证码
     */
    private String generateCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    /**
     * 构建短信内容
     */
    private String buildContent(String code, Integer type, int expireSeconds) {
        String action;
        switch (type) {
            case TYPE_REGISTER:
                action = "注册";
                break;
            case TYPE_LOGIN:
                action = "登录";
                break;
            case TYPE_BIND_PHONE:
                action = "绑定手机";
                break;
            case TYPE_RESET_PASSWORD:
                action = "重置密码";
                break;
            default:
                action = "验证";
        }
        int expireMinutes = expireSeconds / 60;
        return String.format("【宜家商城】您的%s验证码是：%s，%d分钟内有效。如非本人操作，请忽略此短信。", action, code, expireMinutes);
    }
}
