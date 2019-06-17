package com.netease.snailreader.service.readtime.impl.business.message.listener.reward;

import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.business.facade.reward.UserRewardFacade;
import com.netease.snailreader.service.readtime.impl.business.message.listener.BaseListener;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;

@Service
public class RewardMessageHandler extends BaseListener {

    @Autowired
    private UserRewardFacade userRewardFacade;

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.RewardMessageHandler.onCashOutSuccess",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "reward.cash.out.success"))
    public void onCashOutSuccess(Message message) {
        String body = getMessageBody(message);
        long id;
        String appId, payTime, operator, paymentNo;
        try {
            JsonNode jsonNode = JacksonUtil.readTree(body);
            id = jsonNode.get("id").asLong();
            appId = jsonNode.get("appId").asText();
            payTime = jsonNode.get("payTime").asText();
            operator = jsonNode.get("operator").asText();
            paymentNo = jsonNode.get("paymentNo").asText();
        } catch (Exception ex) {
            logger.error("parse cashOut success message error, message: {}, ex: {}", message, ex.getMessage());
            return;
        }
        userRewardFacade
                .CashOutSuccess(id, operator, appId, DateUtil.parseDateTime(payTime, "yyyy-MM-dd HH：mm：ss").getMillis(),
                                paymentNo);
    }
}
