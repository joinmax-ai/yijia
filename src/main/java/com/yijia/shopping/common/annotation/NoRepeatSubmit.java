package com.yijia.shopping.common.annotation;

import java.lang.annotation.*;

/**
 * 防止重复提交注解
 * 在需要防重复提交的接口方法上添加此注
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface NoRepeatSubmit {

    /**
     * 锁定时间(，默款
     */
    int lockTime() default 5;

    /**
     * 锁的key前缀，默认使用方法全限定
     */
    String keyPrefix() default "";

    /**
     * 是否使用用户ID作为key的一部分
     */
    boolean useUserId() default true;

    /**
     * 提示信息
     */
    String message() default "请勿重复提交";
}
