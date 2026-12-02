package com.jzone.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解：标记在 Controller 方法上，通过 AOP 采集并异步发送至 RocketMQ 落库
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperLog {

    /** 模块或操作标题 */
    String title() default "";

    /** 是否记录请求参数 */
    boolean saveRequestData() default true;

    /** 是否记录响应结果 */
    boolean saveResponseData() default true;
}
