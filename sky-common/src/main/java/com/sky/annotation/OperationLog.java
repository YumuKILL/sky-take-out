package com.sky.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {

    /**
     * 模块名，如“员工管理”
     */
    String module() default "";

    /**
     * 操作描述，如“新增员工”
     */
    String operation() default "";
}