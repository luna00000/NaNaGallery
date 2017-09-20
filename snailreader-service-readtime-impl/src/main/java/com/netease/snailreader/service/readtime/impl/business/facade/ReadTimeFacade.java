package com.netease.snailreader.service.readtime.impl.business.facade;

import java.util.ArrayList;
import java.util.List;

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
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.interceptor.message.SendMessage;
import com.netease.snailreader.service.readtime.impl.business.interceptor.message.SendMessages;
import com.netease.snailreader.service.readtime.impl.business.service.ItunesService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.PaymentService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.UserAccountService;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeGainWay;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeType;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.entity.Payment;
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;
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

    @Autowired
    private UserAccountService userAccountService;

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
    @SendMessages(@SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                               routingKey = "readtimetrade.paid",
                               body = "#thisObject.buildReadTimePaidMessage(#payment)"))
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
        paymentService.addPayment(payment);

        long userId = trade.getUserId();
        int days = trade.getDays();
        int gainWay = ReadTimeGainWay.BUY.getIntValue();
        String relatedId = String.valueOf(trade.getTradeId());
        String platform = trade.getPlatform();
        String deviceId = trade.getDeviceId();
        addReadTime(userId, days, gainWay, time, relatedId, platform, deviceId);
    }

    public ReadTime addReadTime(long userId, int days, int gainWay, long time, String relatedId, String platform,
                                String deviceId) {
        long deadLineReadTime = readTimeService.getDeadLineReadTime(userId, false);
        long startTime = 0;
        if (deadLineReadTime > time) {
            startTime = deadLineReadTime;
        } else {
            //23点前购买算一天，23点后购买当天不算
            DateTime dateTime = new DateTime(time);
            startTime = dateTime.withMillisOfDay(0).getMillis();
            if (dateTime.getHourOfDay() >= 23) {
                days++;
            }
        }
        long endTime = startTime + days * DateUtils.MILLIS_PER_DAY;
        ReadTime readTime = ReadTime
                .newInstance(userId, platform, deviceId, time, gainWay, ReadTimeType.DEAD_LINE, relatedId, 0, startTime,
                             endTime);
        readTimeService.addReadTime(readTime);
        return readTime;
    }

    /**
     * 构造IAP方式购买时长成功时发送的消息，用于发送通知消息
     */
    public List<Long> buildReadTimePaidMessage(List<String> transactionIds) {
        List<Payment> payments = paymentService.getPayments(PayPlatform.APPLE, transactionIds);
        List<Long> tradeIds = new ArrayList<Long>();
        for (Payment payment : payments) {
            tradeIds.add(payment.getTradeId());
        }
        return tradeIds;
    }

    @Transactional(rollbackFor = Exception.class)
    @SendMessages(@SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                               routingKey = "readtimetrade.paid",
                               body = "#thisObject.buildReadTimePaidMessage(#returnValue)"))
    public List<String> addIapTrades(long userId, ItunesService.ReceiptInfo receiptInfo, String clientPlatform,
                                     String deviceId, String ip) {
        List<String> lockKeys = new ArrayList<String>();
        try {
            List<String> result = new ArrayList<String>();
            List<ItunesService.PurchaseInfo> infos = new ArrayList<>();
            if (receiptInfo.isSingle()) {
                /**
                 * 如果是单笔凭证，只添加原始订单
                 * 非续订类型的每笔都是原始订单
                 * 续订类型的第一笔为原始订单，后续的续订订单都是该原始订单的子订单（同一个appleId下）
                 * 针对续订类型的后期订单，在苹果服务器通知应用服务器时再帮用户生成持久化记录
                 */
                ItunesService.SingleReceiptInfo singleReceiptInfo = (ItunesService.SingleReceiptInfo) receiptInfo;
                ItunesService.PurchaseInfo purchaseInfo = singleReceiptInfo.getCurrentReceiptInfo();
                if (purchaseInfo.isOriginalTransaction()) {
                    infos.add(purchaseInfo);
                }
            } else {
                /**
                 * 如果是批量凭证，则遍历订单并添加未持久化的订单
                 * 如果有latestReceiptInfos信息，则根据latestReceiptInfos持久化
                 * 如果没有latestReceiptInfos信息，则根据currentReceiptInfos持久化
                 */
                ItunesService.MultiReceiptInfo multiReceiptInfo = (ItunesService.MultiReceiptInfo) receiptInfo;
                if (multiReceiptInfo.hasLatestInfo()) {
                    infos.addAll(multiReceiptInfo.getLatestReceiptInfos());
                } else {
                    infos.addAll(multiReceiptInfo.getCurrentReceiptInfos());
                }
            }

            for (ItunesService.PurchaseInfo info : infos) {
                ReadTimeGood good = readTimeGoodService.getGood(info.getProductId());
                if (good == null) {
                    logger.warn("can not find good, purchaseInfo:{}, userId:{}", info.toJsonString(), userId);
                    continue;
                }

                if (good.isAutoRenewable()) {
                    if (addRenewableIapTrade(info, good, clientPlatform, deviceId, ip, lockKeys)) {
                        result.add(info.getTransactionId());
                    }
                } else {
                    if (addIapTrade(userId, info, good, clientPlatform, deviceId, ip, lockKeys)) {
                        result.add(info.getTransactionId());
                    }
                }
            }
            return result;
        } catch (Exception e) {
            for (int i = 0; i < 3; i++) {
                if (nkvService.removeMulti(lockKeys)) {
                    break;
                }
            }
            throw e;
        }
    }

    /**
     * 添加订阅类型的原始订单或者restore过来的订单
     */
    private boolean addRenewableIapTrade(ItunesService.PurchaseInfo purchaseInfo, ReadTimeGood good,
                                         String clientPlatform, String deviceId, String ip, List<String> lockKeys) {
        String transactionId = purchaseInfo.getTransactionId();
        Payment payment = paymentService.getPayment(PayPlatform.APPLE, transactionId);
        if (payment != null) {
            logger.warn("payment exists, purchaseInfo:{}", purchaseInfo.toJsonString());
            return !payment.isFinish();
        }

        /**
         * 自动续订类型的订单直接绑定到设备账号下
         * 如果是原始订单，则为当前设备账号持久化一条订单记录
         * 如果不是原始订单，则通过originalTransactionId找到原始订单的设备账号，再持久化订单记录
         */
        long userId = 0;
        if (purchaseInfo.isOriginalTransaction()) {
            userId = userAccountService.getDeviceUserId(deviceId);
        } else {
            String originalTransactionId = purchaseInfo.getOriginalTransactionId();
            Payment originalPayment = paymentService.getPayment(PayPlatform.APPLE, originalTransactionId);
            userId = originalPayment == null ? 0 : originalPayment.getUserId();
        }

        if (userId <= 0) {
            logger.warn("device user not exists, purchaseInfo:{}, deviceId:{}", purchaseInfo.toJsonString(), deviceId);
            return false;
        }

        String lockKey = keyMaker.make("iapTransactionLock", transactionId);
        if (!nkvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.warn("transaction is in updating, purchaseInfo:{}, userId:{}", purchaseInfo.toJsonString(), userId);
            return false;
        }
        lockKeys.add(lockKey);

        PayMethod payMethod = purchaseInfo.isSandbox() ? PayMethod.APPLE_IAP_SANDBOX : PayMethod.APPLE_IAP;
        ReadTimeTrade trade = ReadTimeTrade.newInstance(userId, good, payMethod, clientPlatform, deviceId, ip);
        readTimeTradeService.addReadTimeTrade(trade);

        long time = System.currentTimeMillis();
        payment = Payment.newInstance(trade, purchaseInfo, time);
        updateReadTimeTradeAsPaid(trade, payment, purchaseInfo.getPayTime(), time);

        return true;
    }

    private boolean addIapTrade(long userId, ItunesService.PurchaseInfo purchaseInfo, ReadTimeGood good,
                                String clientPlatform, String deviceId, String ip, List<String> lockKeys) {
        String transactionId = purchaseInfo.getTransactionId();
        Payment payment = paymentService.getPayment(PayPlatform.APPLE, transactionId);
        if (payment != null) {
            logger.warn("payment exists, purchaseInfo:{}, userId:{}", purchaseInfo.toJsonString(), userId);
            return !payment.isFinish();
        }

        String lockKey = keyMaker.make("iapTransactionLock", transactionId);
        if (!nkvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.warn("transaction is in updating, purchaseInfo:{}, userId:{}", purchaseInfo.toJsonString(), userId);
            return false;
        }
        lockKeys.add(lockKey);

        PayMethod payMethod = purchaseInfo.isSandbox() ? PayMethod.APPLE_IAP_SANDBOX : PayMethod.APPLE_IAP;
        ReadTimeTrade trade = ReadTimeTrade.newInstance(userId, good, payMethod, clientPlatform, deviceId, ip);
        readTimeTradeService.addReadTimeTrade(trade);

        long time = System.currentTimeMillis();
        payment = Payment.newInstance(trade, purchaseInfo, time);
        updateReadTimeTradeAsPaid(trade, payment, purchaseInfo.getPayTime(), time);

        return true;
    }

    /**
     * 添加订阅类型的续订订单
     */
    @Transactional(rollbackFor = Exception.class)
    @SendMessages(@SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                               routingKey = "readtimetrade.paid",
                               body = "#thisObject.buildReadTimePaidMessage(T(java.util.Collections).singletonList(#purchaseInfo.transactionId))"))
    public void addRenewableIapTrade(ItunesService.PurchaseInfo purchaseInfo) {
        String transactionId = purchaseInfo.getTransactionId();
        Payment payment = paymentService.getPayment(PayPlatform.APPLE, transactionId);
        if (payment != null) {
            logger.warn("payment exists, purchaseInfo:{}", purchaseInfo.toJsonString());
            return;
        }

        Payment originalPayment = paymentService.getPayment(PayPlatform.APPLE, purchaseInfo.getOriginalTransactionId());
        if (originalPayment == null) {
            String msg = String.format("original transaction not exists, purchaseInfo:%s", purchaseInfo.toJsonString());
            logger.error(msg);
            throw new ReadTimeServiceException(msg);
        }
        long userId = originalPayment.getUserId();

        ReadTimeGood good = readTimeGoodService.getGood(purchaseInfo.getProductId());
        if (good == null) {
            logger.warn("good not exists, purchaseInfo:%s", purchaseInfo.toJsonString());
            return;
        }

        String lockKey = keyMaker.make("iapTransactionLock", transactionId);
        if (!nkvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.warn("transaction is in updating, purchaseInfo:%s", purchaseInfo.toJsonString());
            return;
        }

        try {
            PayMethod payMethod = purchaseInfo.isSandbox() ? PayMethod.APPLE_IAP_SANDBOX : PayMethod.APPLE_IAP;
            String clientPlatform = ClientPlatform.IPHONE.getStringValue();
            ReadTimeTrade trade = ReadTimeTrade.newInstance(userId, good, payMethod, clientPlatform, null, null);
            readTimeTradeService.addReadTimeTrade(trade);

            long time = System.currentTimeMillis();
            payment = Payment.newInstance(trade, purchaseInfo, time);
            updateReadTimeTradeAsPaid(trade, payment, purchaseInfo.getPayTime(), time);
        } catch (Exception e) {
            for (int i = 0; i < 3; i++) {
                if (nkvService.remove(lockKey)) {
                    break;
                }
            }
            throw e;
        }
    }
}
