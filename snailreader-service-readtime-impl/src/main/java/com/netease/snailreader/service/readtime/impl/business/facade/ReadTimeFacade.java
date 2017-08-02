package com.netease.snailreader.service.readtime.impl.business.facade;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.time.DateUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.service.readtime.impl.business.interceptor.message.SendMessage;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.PaymentService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeTradeService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.entity.IAP;
import com.netease.snailreader.service.readtime.impl.entity.Payment;
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeGood;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeTrade;

/**
 * @author baizhichao
 */
@Service
public class ReadTimeFacade {

    private static final Logger logger = LoggerFactory.getLogger(ReadTimeFacade.class);

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(ReadTimeFacade.class);

    @Autowired
    private NkvService nkvService;

    @Autowired
    private ReadTimeTradeService readTimeTradeService;

    @Autowired
    private ReadTimeGoodService readTimeGoodService;

    @Autowired
    private LocalReadTimeService readTimeService;

    @Autowired
    private PaymentService paymentService;

    /**
     * 构造购买时长成功时发送的消息，用于发送通知消息
     */
    public List<Long> buildReadTimePaidMessage(Payment payment) {
        List<Long> tradeIds = new ArrayList<Long>();
        if (payment != null) {
            tradeIds.add(payment.getTradeId());
        }
        return tradeIds;
    }

    @SuppressWarnings("deprecation")
    @Transactional(rollbackFor = Exception.class)
    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                 routingKey = "readtimetrade.paid",
                 body = "@readTimeFacade.buildReadTimePaidMessage(#payment)")
    public void updateReadTimeTradeAsPaid(ReadTimeTrade trade, Payment payment, long payTime, long time) {
        if (trade.getTradeStatus() != TradeStatus.UNPAID) {
            logger.error("unexpected trade status, tradeNo:{}, tradeStatus:{}", trade.getTradeNo(),
                         trade.getTradeStatus());
            throw new IllegalStateException("trade status error");
        }

        int count = readTimeTradeService.updateReadTimeTradeAsPaid(trade.getTradeId(), payTime, time);
        if (count != 1) {
            throw new IllegalStateException("update trade status error, tradeNo:" + trade.getTradeNo());
        }

        ReadTime readTime = buildReadTime(trade, time);
        readTimeService.addReadTime(readTime);

        paymentService.addPayment(payment);
    }

    private ReadTime buildReadTime(ReadTimeTrade trade, long time) {
        long userId = trade.getUserId();
        ReadTime readTime = readTimeService.getLatestDeadLineReadTime(userId, false);
        long startTime = 0;
        int days = trade.getDays();
        if (readTime != null && readTime.getEndTime() > time) {
            startTime = readTime.getEndTime();
        } else {
            //23点前购买算一天，23点后购买当天不算
            DateTime dateTime = new DateTime(time);
            startTime = dateTime.withMillisOfDay(0).getMillis();
            if (dateTime.getHourOfDay() >= 23) {
                days++;
            }
        }
        long endTime = startTime + days * DateUtils.MILLIS_PER_DAY;
        return ReadTime.newInstance(trade, time, startTime, endTime);
    }

    /**
     * 构造IAP方式购买时长成功时发送的消息，用于发送通知消息
     */
    public List<Long> buildReadTimePaidMessage(List<IAP> iapList) {
        Set<String> transactionIds = new HashSet<String>();
        for (IAP iap : iapList) {
            transactionIds.add(iap.getTransactionId());
        }

        List<Payment> payments = paymentService.getPayments(PayPlatform.APPLE, transactionIds);
        List<Long> tradeIds = new ArrayList<Long>();
        for (Payment payment : payments) {
            tradeIds.add(payment.getTradeId());
        }
        return tradeIds;
    }

    @Transactional(rollbackFor = Exception.class)
    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                 routingKey = "readtimetrade.paid",
                 body = "@readTimeFacade.buildReadTimePaidMessage(#iapList)")
    public List<String> addIapTrades(long userId, List<IAP> iapList, String clientPlatform, String deviceId,
                                     String ip) {
        List<String> result = new ArrayList<String>();
        List<String> lockKeys = new ArrayList<String>();
        for (IAP iap : iapList) {
            if (addIapTrade(userId, iap, clientPlatform, deviceId, ip, lockKeys)) {
                result.add(iap.getTransactionId());
            }
        }
        return result;
    }

    private boolean addIapTrade(long userId, IAP iap, String clientPlatform, String deviceId, String ip,
                                List<String> lockKeys) {
        String transactionId = iap.getTransactionId();
        Payment payment = paymentService.getPayment(PayPlatform.APPLE, transactionId);
        if (payment != null) {
            logger.warn("payment exists, iap:{}, userId:{}", iap.toJsonString(), userId);
            return !payment.isFinish();
        }

        long time = System.currentTimeMillis();
        ReadTimeGood good = readTimeGoodService.getGood(iap.getProductId());
        if (good == null) {
            logger.warn("can not find good, iap:{}, userId:{}", iap.toJsonString(), userId);
            return false;
        }

        PayMethod payMethod = iap.isSandbox() ? PayMethod.APPLE_IAP_SANDBOX : PayMethod.APPLE_IAP;
        ReadTimeTrade trade = ReadTimeTrade
                .newInstance(userId, good.getDays(), good.getMoney(), payMethod.getStringValue(), clientPlatform,
                             deviceId, ip);

        String lockKey = keyMaker.make("iapTransactionLock", transactionId);
        lockKeys.add(lockKey);
        if (!nkvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            throw new IllegalStateException("transaction is in updating, transactionId:" + transactionId);
        }

        try {
            readTimeTradeService.addReadTimeTrade(trade);
            payment = Payment.newInstance(trade, iap, time);
            updateReadTimeTradeAsPaid(trade, payment, iap.getPayTime(), time);
            return true;
        } catch (Exception e) {
            for (int i = 0; i < 3; i++) {
                if (nkvService.removeMulti(lockKeys)) {
                    break;
                }
            }
            throw e;
        }
    }
}
