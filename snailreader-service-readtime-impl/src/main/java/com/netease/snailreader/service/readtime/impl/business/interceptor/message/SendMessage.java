package com.netease.snailreader.service.readtime.impl.business.interceptor.message;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * the annotation to send message<br>
 * 主要思路是对于所有需要发送消息的地方添加SendMessage注解标记，然后基于这个注解做个切面
 *
 * @author baizhichao
 * @see MessageInterceptor
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.METHOD })
public @interface SendMessage {

    String exchange();

    String routingKey();

    /**
     * 消息内容
     */
    String body();
}
