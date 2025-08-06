package com.haers.finance.aop.notNull;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2024/11/25 16:23
 */

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface notNull {
    String value();
}
