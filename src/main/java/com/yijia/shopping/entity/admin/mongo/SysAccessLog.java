package com.yijia.shopping.entity.admin.mongo;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * 系统访问日志实体类
 */
@Data
@Document(collection = "sys_access_log")
public class SysAccessLog {

    @Id
    private String id;

    /** 自增序号 */
    private Long seqId;

    /** 日志标题 */
    private String title;

    /** 请求地址 */
    private String requestUrl;

    /** 请求方法 GET/POST/PUT/DELETE */
    private String requestMethod;

    /** 日志类型 */
    private String logType;

    /** 操作用户ID */
    private Long userId;

    /** 操作用户名 */
    private String username;

    /** 请求IP */
    private String requestIp;

    /** IP归属地 */
    private String ipLocation;

    /** 操作时间 */
    private LocalDateTime operateTime;

    /** 设备名称 */
    private String deviceName;

    /** 操作系统 */
    private String osName;

    /** 浏览器名称 */
    private String browserName;

    /** 是否移动设备 */
    private Boolean isMobile;

    /** 请求参数 */
    private String requestParams;

    /** 响应结果 */
    private String responseResult;

    /** 操作状态 0失败 1成功 */
    private Integer status;

    /** 错误信息 */
    private String errorMsg;

    /** 耗时（毫秒） */
    private Long costTime;

    /** Controller类名 */
    private String className;

    /** 方法名 */
    private String methodName;
}
