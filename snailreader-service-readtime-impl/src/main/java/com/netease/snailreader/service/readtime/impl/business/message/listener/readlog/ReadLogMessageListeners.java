package com.netease.snailreader.service.readtime.impl.business.message.listener.readlog;

import java.util.List;
import java.util.Set;

import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.Sets;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.business.message.listener.BaseListener;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;

/**
 * @author baizhichao
 */
@Service
public class ReadLogMessageListeners extends BaseListener {

    private List<ReadLogMessageListener> listeners;

    @Autowired(required = false)
    public void setListeners(List<ReadLogMessageListener> listeners) {
        this.listeners = listeners;
    }

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.ReadLogMessageListeners.onReadLogAdd",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "readlog.add"))
    public void onReadLogAdd(Message message) {
        String body = getMessageBody(message);

        long userId;
        Set<Long> bookIds;
        JsonNode clientInfo;
        long time;
        try {
            JsonNode rootNode = JacksonUtil.readTree(body);
            userId = rootNode.get("userId").asLong();
            clientInfo = rootNode.get("clientInfo");
            bookIds = Sets.newHashSet(JacksonUtil.treeToValue(rootNode.get("bookIds"), Long[].class));
            time = rootNode.get("time").asLong(System.currentTimeMillis());
        } catch (Exception e) {
            logger.error("error parse message:{}", message, e);
            return;
        }

        if (userId <= 0) {
            return;
        }

        if (listeners != null) {
            for (ReadLogMessageListener listener : listeners) {
                listener.onReadLogAdd(userId, bookIds, clientInfo, time);
            }
        }
    }

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.ReadLogMessageListeners.onWebReadLogAdd",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "webReadlog.add"))
    public void onWebReadLogAdd(Message message) {
        String body = getMessageBody(message);

        long userId;
        Set<Long> bookIds;
        long time;
        try {
            JsonNode rootNode = JacksonUtil.readTree(body);
            userId = rootNode.get("userId").asLong();
            bookIds = Sets.newHashSet(JacksonUtil.treeToValue(rootNode.get("bookIds"), Long[].class));
            time = rootNode.get("time").asLong(System.currentTimeMillis());
        } catch (Exception e) {
            logger.error("error parse message:{}", message, e);
            return;
        }

        if (userId <= 0) {
            return;
        }

        if (listeners != null) {
            for (ReadLogMessageListener listener : listeners) {
                listener.onWebReadLogAdd(userId, bookIds, time);
            }
        }
    }
}
