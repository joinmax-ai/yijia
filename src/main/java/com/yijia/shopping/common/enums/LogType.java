package com.yijia.shopping.common.enums;

/**
 * 日志操作类型枚举
 */
public enum LogType {

    /** 新增 */
    CREATE("CREATE", "新增"),

    /** 修改 */
    UPDATE("UPDATE", "修改"),

    /** 删除 */
    DELETE("DELETE", "删除"),

    /** 查询 */
    QUERY("QUERY", "查询"),

    /** 导出 */
    EXPORT("EXPORT", "导出"),

    /** 导入 */
    IMPORT("IMPORT", "导入"),

    /** 登录 */
    LOGIN("LOGIN", "登录"),

    /** 登出 */
    LOGOUT("LOGOUT", "登出"),

    /** 其他 */
    OTHER("OTHER", "其他");

    private final String code;
    private final String name;

    LogType(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
