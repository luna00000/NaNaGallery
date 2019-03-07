package com.netease.snailreader.service.readtime.impl.business.message.listener.mall;

import java.util.List;

import org.apache.commons.lang.StringUtils;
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
import com.netease.snailreader.common.util.NumberUtil;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanExceptionInfo;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelCallback;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderPackageCallback;
import com.netease.snailreader.service.readtime.impl.business.message.listener.BaseListener;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
<<<<<<< HEAD
import com.netease.snailreader.service.readtime.impl.entity.yanxuan.YanXuanRefundAddress;
=======
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;
>>>>>>> 930f5f1b69034d954911742af956edb0049d79ec

/**
 * @author xuqiang
 * @since 2019-02-28
 */
@Service
public class MallMessageListeners extends BaseListener {

    private Logger logger = LoggerFactory.getLogger("MALL_MESSAGE");

    @Autowired
    private MallOrderService mallOrderService;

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
        long orderId = NumberUtil.parseLong(body, 0, false);
        if (orderId <= 0) {
            return;
        }

        MallOrder mallOrder = mallOrderService.getMallOrder(orderId);
        if (mallOrder == null || mallOrder.getTradeStatus() != TradeStatus.PAID) {
            return;
        }

        if (mallMessageListeners != null) {
            for (MallMessageListener listener : mallMessageListeners) {
                listener.onOrderPaid(mallOrder);
            }
        }
    }

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.MallMessageListeners.onOrderCancel",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "yanxuan.callback.order.cancel"))
    public void onOrderCancel(Message message) {
        String body = getMessageBody(message);

        YanXuanOrderCancelCallback callback = null;
        try {
            callback = JacksonUtil.readValue(JacksonUtil.readTree(body).get("orderCancelResult").asText(),
                                             YanXuanOrderCancelCallback.class);
        } catch (Exception e) {
            logger.error("error parse message:{}", message, e);
            return;
        }
        if (callback == null || StringUtils.isEmpty(callback.getOrderId())) {
            logger.error("invalid yanXuanOrderCancelCallback, message: {}", message);
            return;
        }
        if (mallMessageListeners != null) {
            for (MallMessageListener listener : mallMessageListeners) {
                listener.onOrderCancel(callback);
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

        YanXuanOrderPackageCallback callback = null;
        try {
            callback = JacksonUtil.readValue(JacksonUtil.readTree(body).get("orderPackage").asText(),
                                             YanXuanOrderPackageCallback.class);
        } catch (Exception e) {
            logger.error("error parse message:{}", message, e);
            return;
        }
        if (callback == null || callback.getPackageId() <= 0) {
            logger.error("invalid yanXuanOrderPackageCallback, message: {}", message);
            return;
        }
        if (mallMessageListeners != null) {
            for (MallMessageListener listener : mallMessageListeners) {
                listener.onOrderDelivered(callback);
            }
        }
    }

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.MallMessageListeners.onOrderExceptional",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "yanxuan.notification.order.exceptional"))
    public void onOrderExceptional(Message message) {
        String body = getMessageBody(message);

        YanXuanExceptionInfo exceptionInfo = null;
        try {
            exceptionInfo = JacksonUtil
                    .readValue(JacksonUtil.readTree(body).get("exceptionInfo").asText(), YanXuanExceptionInfo.class);
        } catch (Exception e) {
            logger.error("error parse message:{}", message, e);
            return;
        }
        if (exceptionInfo == null) {
            logger.error("invalid yanXuanNotificationOrderExceptional, message: {}", body);
            return;
        }
        if (mallMessageListeners != null) {
            for (MallMessageListener listener : mallMessageListeners) {
                listener.onOrderExceptional(exceptionInfo);
            }
        }
    }

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.MallMessageListeners.onRefundAddress",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "yanxuan.notification.order.refund.address"))
    public void onRefundAddress(Message message) {
        String body = getMessageBody(message);
        if (StringUtils.isEmpty(body)) {
            return;
        }
        YanXuanRefundAddress refundAddress = JacksonUtil
                .readValue(JacksonUtil.readTree(body).get("refundAddress").asText(), YanXuanRefundAddress.class);
        if (refundAddress == null) {
            logger.error("invalid YanXuanRefundAddress, message: {}", body);
            throw new IllegalStateException("invalid YanXuanRefundAddress");
        }
        if (mallMessageListeners != null) {
            for (MallMessageListener listener : mallMessageListeners) {
                listener.onRefundAddress(refundAddress);
            }
        }
    }
}
