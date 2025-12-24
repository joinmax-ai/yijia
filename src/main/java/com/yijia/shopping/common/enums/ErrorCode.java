package com.yijia.shopping.common.enums;

import lombok.Getter;

/**
 * 错误码枚举
 */
@Getter
public enum ErrorCode {

    // 通用错误 (5000-5099)
    SUCCESS(0, "成功"),
    SYSTEM_ERROR(5000, "系统异常"),
    PARAM_ERROR(5001, "参数缺失或格式错误"),
    SIGN_ERROR(5002, "签名验证失败"),
    TOKEN_INVALID(5003, "令牌无效或已过期"),
    TOKEN_EMPTY(5004, "令牌不能为空"),
    RATE_LIMIT(5005, "请求频率超限"),
    IP_NOT_ALLOWED(5006, "IP地址不在白名单"),

    // 认证错误 (5100-5199)
    AUTH_FAILED(5100, "认证失败"),
    USERNAME_PASSWORD_ERROR(5101, "用户名或密码错误"),
    ACCOUNT_DISABLED(5102, "账号已禁用"),
    REFRESH_TOKEN_INVALID(5103, "刷新令牌无效"),

    // 商品错误 (5200-5299)
    PRODUCT_NOT_FOUND(5200, "商品不存在"),
    PRODUCT_OFFLINE(5201, "商品已下架"),
    STOCK_NOT_ENOUGH(5202, "库存不足"),
    REGION_NOT_DELIVERABLE(5203, "该地区不支持配送"),
    CATEGORY_NOT_FOUND(5204, "品目代码不存在"),
    PRICE_ERROR(5205, "商品价格异常"),

    // 订单错误 (5300-5399)
    ORDER_NOT_FOUND(5300, "订单不存在"),
    ORDER_STATUS_ERROR(5301, "订单状态不允许该操作"),
    ORDER_CREATE_FAILED(5302, "订单创建失败"),
    ORDER_CANCELLED(5303, "订单已取消"),
    ORDER_COMPLETED(5304, "订单已完成，不可取消"),
    ORDER_SHIPPED(5305, "已发货，不可取消"),

    // 购物车错误(5400-5449)
    CART_EMPTY(5400, "购物车为空"),
    CART_ITEM_NOT_FOUND(5401, "购物车商品不存在"),
    CART_ITEM_EXISTS(5402, "商品已在购物车中"),
    CART_QUANTITY_EXCEED(5403, "商品数量超出限制"),

    // 地址错误 (5450-5499)
    ADDRESS_NOT_FOUND(5450, "地址不存在"),
    ADDRESS_LIMIT_EXCEED(5451, "收货地址数量超出限制"),

    // 款货错误(5500-5599)
    RETURN_NOT_FOUND(5500, "款货申请不存在"),
    RETURN_STATUS_ERROR(5501, "款货状态不允许该操作"),
    RETURN_ALREADY_EXISTS(5502, "该商品已申请款货"),

    // 库存错误 (5600-5649)
    STOCK_NOT_FOUND(5600, "商品库存信息不存在"),

    // 通用业务错误 (5900-5999)
    REPEAT_SUBMIT(5900, "请勿重复提交"),
    LOCK_FAILED(5901, "操作繁忙，请稍后重试");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
