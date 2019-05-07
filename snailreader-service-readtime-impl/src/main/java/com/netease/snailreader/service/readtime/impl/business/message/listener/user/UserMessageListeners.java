package com.netease.snailreader.service.readtime.impl.business.message.listener.user;

import java.util.List;

import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.business.message.listener.BaseListener;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;

/**
 * @author baizhichao
 */
@Service
public class UserMessageListeners extends BaseListener {

    @Autowired(required = false)
    private List<UserMessageListener> listeners;

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.UserMessageListeners.onUserLogin",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "user.login"))
    public void onUserLogin(Message message) {
        String body = getMessageBody(message);

        long userId;
        long loginAccountId;
        long time;
        JsonNode clientInfo;
        try {
            JsonNode jsonNode = JacksonUtil.readTree(body);
            userId = jsonNode.get("userId").asLong();
            loginAccountId = jsonNode.get("loginAccountId").asLong();
            time = jsonNode.at("/time").asLong(System.currentTimeMillis());
            clientInfo = jsonNode.get("clientInfo");
        } catch (Exception e) {
            logger.error("error parse message:{}", message, e);
            return;
        }

        if (userId <= 0 || loginAccountId <= 0) {
            return;
        }

        if (listeners != null) {
            for (UserMessageListener listener : listeners) {
                listener.onUserLogin(userId, loginAccountId, time, clientInfo);
            }
        }
    }

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.UserMessageListeners.onUserAdd",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "user.add"))
    public void onUserAdd(Message message) {
        String body = getMessageBody(message);
        long userId;
        try {
            userId = Long.parseLong(body);
        } catch (RuntimeException ex) {
            logger.error("error parse message: {}", body);
            return;
        }
        if (userId <= 0) {
            return;
        }
        if (listeners != null) {
            for (UserMessageListener listener : listeners) {
                listener.onUserAdd(userId);
            }
        }
    }
}
