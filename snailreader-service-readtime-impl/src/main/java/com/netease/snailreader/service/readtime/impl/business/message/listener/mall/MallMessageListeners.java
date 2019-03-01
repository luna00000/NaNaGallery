package com.netease.snailreader.service.readtime.impl.business.message.listener.mall;

import java.util.List;

import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.business.message.listener.BaseListener;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;

/**
 * @author xuqiang
 * @since 2019-02-28
 */
@Service
public class MallMessageListeners extends BaseListener {

    @Autowired(required = false)
    private List<MallMessageListener> mallMessageListeners;

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.MallMessageListeners.onOrderPaid",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "mall.order.paid"))
    public void onOrderPaid(Message message) {
        String body = getMessageBody(message);
        long orderId = Long.parseLong(body);

        if (mallMessageListeners != null && orderId > 0) {
            for (MallMessageListener listener : mallMessageListeners) {
                listener.onOrderPaid(orderId);
            }
        }
    }

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.MallMessageListeners.onOrderDelivered",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "yanxuan.notification.order.delivered"))
    public void onOrderDelivered(Message message) {
        String body = getMessageBody(message);
        System.out.println(body);
    }
}
