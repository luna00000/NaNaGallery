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
import com.netease.snailreader.service.readtime.impl.business.interceptor.message.SendMessage;
import com.netease.snailreader.service.readtime.impl.business.interceptor.message.SendMessages;
import com.netease.snailreader.service.readtime.impl.business.service.ExpireReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.IapBindService;
import com.netease.snailreader.service.readtime.impl.business.service.ItunesService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.PaymentService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeTradeService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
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
    private LocalReadTimeService localReadTimeService;

    @Autowired
    private ExpireReadTimeService expireReadTimeService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private IapBindService iapBindService;

    @Autowired
    private TransactionSupport transactionSupport;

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
    public void updateReadTimeTradeAsPaid(ReadTimeTrade trade, Payment payment, long payTime) {
        if (trade.getTradeStatus() != TradeStatus.UNPAID) {
            logger.error("unexpected trade status, tradeNo:{}, tradeStatus:{}", trade.getTradeNo(),
                         trade.getTradeStatus());
            throw new IllegalStateException("trade status error");
        }

        int count = readTimeTradeService.updateReadTimeTradeAsPaid(trade.getTradeId(), payTime);
        if (count != 1) {
            throw new IllegalStateException("update trade status error, tradeNo:" + trade.getTradeNo());
        }
        paymentService.addPayment(payment);

        long userId = trade.getUserId();
        int days = trade.getDays();
        int gainWay = ReadTimeGainWay.BUY.getIntValue();
        long nowTime = System.currentTimeMillis();
        String relatedId = String.valueOf(trade.getTradeId());
        String platform = trade.getPlatform();
        String deviceId = trade.getDeviceId();
        addDeadLineReadTime(userId, days, gainWay, nowTime, relatedId, platform, deviceId);
    }

    public void addDeadLineReadTime(final long userId, int days, final int gainWay, final long nowTime,
                                    final String relatedId, final String platform, final String deviceId) {
        final long expireReadTime = expireReadTimeService.getExpireReadTime(userId);
        long startTime = 0;
        if (expireReadTime > nowTime) {
            startTime = expireReadTime;
        } else {
            //23点前购买算一天，23点后购买当天不算
            DateTime dateTime = new DateTime(nowTime);
            startTime = dateTime.withMillisOfDay(0).getMillis();
            if (dateTime.getHourOfDay() >= 23) {
                days++;
            }
        }
        final long endTime = startTime + days * DateUtils.MILLIS_PER_DAY;
        ReadTimeType type = ReadTimeType.DEAD_LINE;
        final ReadTime readTime = ReadTime
                .newInstance(userId, platform, deviceId, nowTime, gainWay, type, relatedId, 0, startTime, endTime);

        transactionSupport.doWithTransaction(new Runnable() {
            @Override
            public void run() {
                localReadTimeService.addReadTime(readTime);
                expireReadTimeService.updateExpireReadTime(userId, endTime);
            }
        });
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
            List<ItunesService.PurchaseInfo> infos = getPurchaseInfos(receiptInfo);

            //add original transaction
            for (ItunesService.PurchaseInfo info : infos) {
                if (info.isOriginalTransaction()) {
                    if (addIapTrade(userId, info, clientPlatform, deviceId, ip, lockKeys)) {
                        result.add(info.getTransactionId());
                    }
                }
            }

            //add non original transaction
            for (ItunesService.PurchaseInfo info : infos) {
                if (!info.isOriginalTransaction()) {
                    if (addIapTrade(userId, info, clientPlatform, deviceId, ip, lockKeys)) {
                        result.add(info.getTransactionId());
                    }
                }
            }

            return result;
        } catch (Exception e) {
            if (!lockKeys.isEmpty()) {
                for (int i = 0; i < 3; i++) {
                    if (nkvService.removeMulti(lockKeys)) {
                        break;
                    }
                }
            }
            throw e;
        }
    }

    private List<ItunesService.PurchaseInfo> getPurchaseInfos(ItunesService.ReceiptInfo receiptInfo) {
        List<ItunesService.PurchaseInfo> infos = new ArrayList<>();
        if (receiptInfo.isSingle()) {
            /**
             * 如果是单笔凭证
             * 非续订类型没有latestReceiptInfo信息
             * 续订类型会有latestReceiptInfo信息，每次都取最新的(续订未到期切换套餐客户端也会提交凭证[currentReceiptInfo]，实际上交易未发生，这个时候使用currentReceiptInfo的话会有问题)
             */
            ItunesService.SingleReceiptInfo singleReceiptInfo = (ItunesService.SingleReceiptInfo) receiptInfo;
            if (singleReceiptInfo.hasLatestInfo()) {
                infos.add(singleReceiptInfo.getLatestReceiptInfo());
            } else {
                infos.add(singleReceiptInfo.getCurrentReceiptInfo());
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
        return infos;
    }

    @Transactional(rollbackFor = Exception.class)
    @SendMessages(@SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                               routingKey = "readtimetrade.paid",
                               body = "#thisObject.buildReadTimePaidMessage(T(java.util.Collections).singletonList(#purchaseInfo.transactionId))"))
    public boolean addIapTrade(long userId, ItunesService.PurchaseInfo purchaseInfo, String clientPlatform,
                               String deviceId, String ip, List<String> lockKeys) {
        String transactionId = purchaseInfo.getTransactionId();
        Payment payment = paymentService.getPayment(PayPlatform.APPLE, transactionId);
        if (payment != null) {
            // logger.warn("payment exists, purchaseInfo:{}", purchaseInfo.toJsonString());
            return true;
        }

        ReadTimeGood good = readTimeGoodService.getGood(purchaseInfo.getProductId());
        if (good == null) {
            logger.warn("can not find good, purchaseInfo:{}, userId:{}", purchaseInfo.toJsonString(), userId);
            return false;
        }

        /**
         * 续订类型的订单，有起始订单跟子订单的区分(同一个appleId下，第一笔续订订单是起始订单，后续的订单都是起始订单的子订单，通过originalTransactionId关联)
         * 如果是原始订单，则为当前账号持久化一条订单记录
         * 如果是子订单，则通过originalTransactionId找到原始订单的账号，为原始订单的账号再持久化一条订单记录
         */
        if (purchaseInfo.isRenewableTransaction()) {
            String originalTransactionId = purchaseInfo.getOriginalTransactionId();
            long bindUserId = iapBindService.getBindUserId(originalTransactionId);
            if (bindUserId > 0) {
                userId = bindUserId;
            } else if (userId > 0) {
                iapBindService.bindUserId(originalTransactionId, userId);
            }
        }

        if (userId <= 0) {
            throw new IllegalStateException("userId can not <= 0");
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

        payment = Payment.newInstance(trade, purchaseInfo);
        updateReadTimeTradeAsPaid(trade, payment, purchaseInfo.getPayTime());

        return true;
    }
}
