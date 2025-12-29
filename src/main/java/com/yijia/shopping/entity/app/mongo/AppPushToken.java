package com.yijia.shopping.entity.app.mongo;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * App推送Token文档（MongoDB）
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Data
@Document(collection = "app_push_token")
public class AppPushToken {

    @Id
    private String id;

    /** 会员ID */
    @Indexed
    private Long memberId;

    /** 设备ID */
    @Indexed(unique = true)
    private String deviceId;

    /** 推送Token */
    private String pushToken;

    /** 平台类型：1 Android 2 iOS */
    private Integer platform;

    /** App版本号 */
    private String appVersion;

    /** 设备型号 */
    private String deviceModel;

    /** 操作系统版本 */
    private String osVersion;

    /** 是否启用推送 */
    private Boolean pushEnabled;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 最后活跃时间 */
    private LocalDateTime lastActiveTime;
}
