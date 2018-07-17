package com.netease.snailreader.service.readtime.impl.business.message;

import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.business.service.freelocation.FreeLocationStatisService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.entity.free.FreeLocationStatis;

@Service
public class FreeLogMessageHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(FreeLogMessageHandler.class);
    
    @Autowired
    private FreeLocationStatisService freeLocationStatisService;
    
    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.FreeLogMessageHandler.addFreeLogs",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "freelog.add")) 
    public void addFreeLogs(Message message) {
        
        String body = new String(message.getBody());
        
        try {            
            List<FreeLocationStatis> freeLogs = Arrays.asList(JacksonUtil.readValue(body, FreeLocationStatis[].class));
            
            freeLocationStatisService.addOrUpdate(freeLogs);
        } catch (Exception e) {
            logger.error("error add freelocation statis, message:{} ", body, e);
        }
    }
}
