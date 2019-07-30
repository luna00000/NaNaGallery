package com.netease.snailreader.service.readtime.impl.business.message.listener.pay;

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

import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.common.util.NumberUtil;
import com.netease.snailreader.service.readtime.impl.business.message.listener.BaseListener;
import com.netease.snailreader.service.readtime.impl.business.service.PayInspireService;
import com.netease.snailreader.service.readtime.impl.business.service.RefundTradeService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.RefundStatus;
import com.netease.snailreader.service.readtime.impl.entity.PayInspire;
import com.netease.snailreader.service.readtime.impl.entity.RefundTrade;

/**
 * @author xuqiang
 * @since 2019-03-28
 */
@Service
public class PayMessageListeners extends BaseListener {

    private static final Logger logger = LoggerFactory.getLogger("MALL_MESSAGE");

    @Autowired
    private List<PayMessageListener> payMessageListeners;

    @Autowired
    private RefundTradeService refundTradeService;

    @Autowired
    private PayInspireService payInspireService;

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.PayMessageListeners.onPayRefund",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "pay.common.refund"))
    public void onPayRefund(Message message) {
        String body = getMessageBody(message);
        String refundNo;
        PayMethod payMethod;
        int totalMoney;
        try {
            JsonNode jsonNode = JacksonUtil.readTree(body);
            refundNo = jsonNode.get("refundNo").asText();
            payMethod = PayMethod.parse(jsonNode.get("payMethod").asText());
            totalMoney = Integer.parseInt(jsonNode.get("totalMoney").asText());
        } catch (Exception ex) {
            logger.error("parse refund message error, message: {}, ex: {}", message, ex.getMessage());
            return;
        }
        RefundTrade refundTrade = refundTradeService.getRefundTrade(refundNo);
        if (refundTrade == null) {
            logger.error("refund trade not found, refundNo: {}", body);
            return;
        }
        if (refundTrade.getRefundStatus() == RefundStatus.SUCCESS) {
            return;
        }
        if (payMessageListeners != null) {
            for (PayMessageListener listener : payMessageListeners) {
                listener.refund(refundTrade, payMethod, totalMoney);
            }
        }
    }

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.PayMessageListeners.onPayInspireUsed",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "payInspire.used"))
    public void onPayInspireUsed(Message message) {
        String body = getMessageBody(message);
        long id = NumberUtil.parseLong(body, 0, false);
        if (id <= 0) {
            return;
        }

        SqlQuery sqlQuery = new SqlQuery().whereEquals("id", id);
        PayInspire payInspire = payInspireService.getBySqlQuery(sqlQuery);
        if (payInspire == null || !payInspire.isUsed()) {
            return;
        }

        if (payMessageListeners != null) {
            for (PayMessageListener listener : payMessageListeners) {
                listener.onPayInspireUsed(payInspire);
            }
        }
    }
}
