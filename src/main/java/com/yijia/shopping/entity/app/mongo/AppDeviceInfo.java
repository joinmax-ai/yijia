package com.yijia.shopping.entity.app.mongo;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * App设备信息文档（MongoDB）
 * 
 * @author YiJia
 * @date 2025-12-29
 */
@Data
@Document(collection = "app_device_info")
public class AppDeviceInfo {

    @Id
    private String id;

    /** 会员ID */
    @Indexed
    private Long memberId;

    /** 设备ID */
    @Indexed(unique = true)
    private String deviceId;

    /** 平台类型：1 Android 2 iOS */
    private Integer platform;

    /** 设备型号 */
    private String deviceModel;

    /** 设备品牌 */
    private String deviceBrand;

    /** 屏幕分辨率 */
    private String screenResolution;

    /** 操作系统版本 */
    private String osVersion;

    /** App版本号 */
    private String appVersion;

    /** 网络类型：1 WiFi 2 4G 3 5G */
    private Integer networkType;

    /** 运营商 */
    private String carrier;

    /** 首次安装时间 */
    private LocalDateTime firstInstallTime;

    /** 最后活跃时间 */
    private LocalDateTime lastActiveTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
