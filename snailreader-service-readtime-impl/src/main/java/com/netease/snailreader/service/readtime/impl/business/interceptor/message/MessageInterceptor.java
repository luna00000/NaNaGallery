package com.netease.snailreader.service.readtime.impl.business.interceptor.message;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.expression.BeanFactoryResolver;
import org.springframework.core.Ordered;

import com.netease.snailreader.service.readtime.impl.business.interceptor.SpelExpressionSupport;

/**
 * @author baizhichao
 */
@Aspect
public class MessageInterceptor extends SpelExpressionSupport implements Ordered, BeanFactoryAware {
    private static final Logger logger = LoggerFactory.getLogger(MessageInterceptor.class);

    @Autowired
    @Qualifier("rabbitTemplate")
    private RabbitTemplate rabbitTemplate;

    @Override
    public int getOrder() {
        return 1;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        setBeanResolver(new BeanFactoryResolver(beanFactory));
    }

    @Around("execution(* com.netease.snailreader.service.readtime.impl.business..*.*(..))" + " && " +
            "@annotation(sendMessages)")
    public Object invoke(ProceedingJoinPoint pjp, SendMessages sendMessages) throws Throwable {
        // get the arguments before proceed because the arguments may changed after proceed
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        Method method = sig.getMethod();
        Object[] arguments = pjp.getArgs();

        Object obj = pjp.proceed();

        Map<String, Object> variables = new HashMap<>();
        //make the proxied object to evaluate, only available in proxy target mode
        variables.put("thisObject", pjp.getTarget());
        // make the return value to evaluate
        variables.put("returnValue", obj);
        for (SendMessage sendMessage : sendMessages.value()) {
            sendMessage(sendMessage, method, arguments, variables);
        }

        return obj;
    }

    private void sendMessage(SendMessage sendMessage, Method method, Object[] arguments,
                             Map<String, Object> variables) {
        try {
            Object body = evaluate(sendMessage.body(), method, arguments, variables);
            if (body == null) {
                return;
            }
            rabbitTemplate.convertAndSend(sendMessage.exchange(), sendMessage.routingKey(), body);
        } catch (Exception e) {
            logger.error("send message error", e);
        }
    }
}
