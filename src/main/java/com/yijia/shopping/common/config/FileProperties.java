package com.yijia.shopping.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 文件存储配置属性类
 * 支持本地存储和OSS存储，可以同时启用
 */
@Data
@Component
@ConfigurationProperties(prefix = "file")
public class FileProperties {

    /** 默认存储类型: local/oss */
    private String defaultType = "local";

    /** 本地存储配置 */
    private Local local = new Local();

    /** OSS存储配置 */
    private Oss oss = new Oss();

    @Data
    public static class Local {
        /** 是否启用用 */
        private boolean enable = true;
        /** 访问域名 */
        private String domain = "http://localhost:8080";
        /** URL前缀 */
        private String prefix = "/upload";
        /** 存储路径 */
        private String path = "./upload";
    }

    @Data
    public static class Oss {
        /** 是否启用用 */
        private boolean enable = false;
        /** 端点 */
        private String endpoint = "";
        /** AccessKey ID */
        private String accessKeyId = "";
        /** AccessKey Secret */
        private String accessKeySecret = "";
        /** Bucket名称 */
        private String bucketName = "";
        /** 访问域名 */
        private String domain = "";
        /** 前缀 */
        private String prefix = "";
    }
}
