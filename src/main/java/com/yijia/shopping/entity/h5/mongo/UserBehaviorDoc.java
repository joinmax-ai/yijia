package com.yijia.shopping.entity.h5.mongo;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 用户行为日志 MongoDB文档
 */
@Data
@Document(collection = "user_behavior")
public class UserBehaviorDoc {

    @Id
    private String id;

    /** 会员ID (未登录为null) */
    private Long memberId;

    /** 设备ID */
    private String deviceId;

    /** 行为类型: view浏览 cart加购 favorite收藏 search搜索 order下单 */
    private String type;

    /** 商品ID */
    private Long productId;

    /** 搜索关键*/
    private String keyword;

    /** 分类ID */
    private Long categoryId;

    /** 页面路径 */
    private String pagePath;

    /** 停留时长（秒*/
    private Integer duration;

    /** 设备信息 */
    private DeviceInfo device;

    /** 扩展数据 */
    private Map<String, Object> extra;

    /** 创建时间 */
    private LocalDateTime createTime;

    @Data
    public static class DeviceInfo {
        private String platform; // android/ios/web/miniprogram
        private String version;
        private String brand;
        private String model;
        private String ip;
    }
}
