package com.yijia.shopping.entity.h5.mongo;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * 通知消息文档
 */
@Data
@Document(collection = "notification")
public class NotificationDoc {

    @Id
    private String id;

    /** 会员ID (0表示系统/管理员通知) */
    private Long memberId;

    /** 通知类型：1系统 2订单 3促销 4升级 5库存告警 */
    private Integer type;

    /** 标题 */
    private String title;

    /** 内容 */
    private String content;

    /** 是否已读 */
    private Boolean isRead;

    /** 扩展数据(JSON) */
    private String extraData;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 阅读时间 */
    private LocalDateTime readTime;
}
