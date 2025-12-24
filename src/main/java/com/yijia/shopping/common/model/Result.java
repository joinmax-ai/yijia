package com.yijia.shopping.common.model;

import com.yijia.shopping.common.enums.ErrorCode;
import lombok.Data;

/**
 * 统一响应结果
 * 成功: {"success": true, "message": "...", "result": {...}}
 * 失败: {"success": false, "code": 50xx, "desc": "错误描述"}
 */
@Data
public class Result<T> {

    private Boolean success;
    private String message;
    private T result;
    private Integer code;

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setSuccess(true);
        result.setMessage("操作成功");
        result.setCode(200);
        result.setResult(data);
        return result;
    }

    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.setSuccess(true);
        result.setMessage(message);
        result.setCode(200);
        result.setResult(data);
        return result;
    }

    public static <T> Result<T> fail(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setSuccess(false);
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    public static <T> Result<T> fail(ErrorCode errorCode) {
        return fail(errorCode.getCode(), errorCode.getMessage());
    }

    public static <T> Result<T> fail(ErrorCode errorCode, String message) {
        return fail(errorCode.getCode(), message);
    }

    public static <T> Result<T> fail(String message) {
        return fail(500, message);
    }

    public static <T> Result<T> error(String message) {
        return fail(500, message);
    }
}
