package com.yijia.shopping.common.model;

import com.yijia.shopping.common.enums.ErrorCode;
import lombok.Data;

/**
 * 政府接口专用响应结果
 * 使用5000系列状态码：
 * - 5000: 操作成功
 * - 5001: 参数错误
 * - 5002: 签名验证失败
 * - 5003: 令牌无效
 * - 5100+: 业务错误
 */
@Data
public class GovResult<T> {

    /** 响应码 */
    private Integer code;

    /** 响应消息 */
    private String message;

    /** 响应数据 */
    private T data;

    /** 时间戳 */
    private Long timestamp;

    public GovResult() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功响应
     */
    public static <T> GovResult<T> success(T data) {
        GovResult<T> result = new GovResult<>();
        result.setCode(5000);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    /**
     * 成功响应（带消息）
     */
    public static <T> GovResult<T> success(String message, T data) {
        GovResult<T> result = new GovResult<>();
        result.setCode(5000);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    /**
     * 成功响应（无数据）
     */
    public static <T> GovResult<T> success() {
        return success(null);
    }

    /**
     * 失败响应
     */
    public static <T> GovResult<T> fail(Integer code, String message) {
        GovResult<T> result = new GovResult<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    /**
     * 失败响应（使用ErrorCode枚举）
     */
    public static <T> GovResult<T> fail(ErrorCode errorCode) {
        return fail(errorCode.getCode(), errorCode.getMessage());
    }

    /**
     * 失败响应（使用ErrorCode枚举，自定义消息）
     */
    public static <T> GovResult<T> fail(ErrorCode errorCode, String message) {
        return fail(errorCode.getCode(), message);
    }

    /**
     * 参数错误
     */
    public static <T> GovResult<T> paramError(String message) {
        return fail(5001, message);
    }

    /**
     * 签名错误
     */
    public static <T> GovResult<T> signError() {
        return fail(5002, "签名验证失败");
    }

    /**
     * 令牌无效
     */
    public static <T> GovResult<T> tokenInvalid() {
        return fail(5003, "令牌无效或已过期");
    }

    /**
     * 系统错误
     */
    public static <T> GovResult<T> error(String message) {
        return fail(5999, message);
    }
}
