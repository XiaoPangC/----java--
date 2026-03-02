package com.zjwl.packagetool.util;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Create by f on 2020-06-22
 * Use for 参数检查注解
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ParamsCheckAnnotation {
    /**
     * 方法参数不能为空
     */
    boolean isCallNull() default false;
}
