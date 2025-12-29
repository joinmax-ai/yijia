package com.yijia.shopping.entity.h5.mongo;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * 短信验证码记录
 */
@Data
@Document(collection = "sms_record")
public class SmsRecordDoc {

    @Id
    private String id;

    /** 手机号 */
    private String phone;

    /** 验证码 */
    private String code;

    /** 短信类型: 1-注册, 2-登录, 3-绑定手机, 4-修改密码 */
    private Integer type;

    /** 短信内容 */
    private String content;

    /** 状态: 0-未验证, 1-已验证, 2-已过期 */
    private Integer status;

    /** 会员ID（如果已登录） */
    private Long memberId;

    /** IP地址 */
    private String ip;

    /** 过期时间 */
    private LocalDateTime expireTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 验证时间 */
    private LocalDateTime verifyTime;
}
