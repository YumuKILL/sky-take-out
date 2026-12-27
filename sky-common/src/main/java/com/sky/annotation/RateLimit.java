package com.sky.annotation;

import java.lang.annotation.*;

/**
 * 接口限流注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /**
     * 自定义 key，不填则用方法签名
     */
    String key() default "";

    /**
     * 窗口内允许的最大请求数
     */
    int limit() default 20;

    /**
     * 窗口大小，单位秒
     */
    int window() default 60;

    /**
     * 限流维度：USER 按用户 id，IP 按客户端 IP
     */
    LimitType type() default LimitType.USER;

    enum LimitType {
        USER, IP
    }
}