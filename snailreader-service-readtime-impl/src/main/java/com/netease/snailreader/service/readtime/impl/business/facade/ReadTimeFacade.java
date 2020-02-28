package com.netease.snailreader.service.readtime.impl.business.facade;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.message.SendMessage;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.CollectionUtil;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.impl.business.service.ExpireReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.IapBindService;
import com.netease.snailreader.service.readtime.impl.business.service.ItunesService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserBalanceService;
import com.netease.snailreader.service.readtime.impl.business.service.PayInspireService;
import com.netease.snailreader.service.readtime.impl.business.service.PaymentService;
import com.netease.snailreader.service.readtime.impl.business.service.PropertiesService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.UserAccountService;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.constant.PropertyName;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeGainWay;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeType;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.UserBalanceGainWay;
import com.netease.snailreader.service.readtime.impl.entity.ExpireReadTime;
import com.netease.snailreader.service.readtime.impl.entity.IapBind;
import com.netease.snailreader.service.readtime.impl.entity.PayInspire;
import com.netease.snailreader.service.readtime.impl.entity.Payment;
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;
import com.netease.snailreader.service.readtime.impl.entity.trade.ReadTimeTrade;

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
    private UserAccountService userAccountService;

    @Autowired
    private LocalUserBalanceService localUserBalanceService;

    @Autowired
    private PropertiesService propertiesService;

    @Autowired
    private PayInspireService payInspireService;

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
                 body = "#thisObject.buildReadTimePaidMessage(#payment)")
    public void updateReadTimeTradeAsPaid(ReadTimeTrade trade, Payment payment, long payTime) {
        if (trade.getTradeStatus() != TradeStatus.UNPAID) {
            logger.error("unexpected trade status, tradeNo:{}, tradeStatus:{}", trade.getTradeNo(),
                         trade.getTradeStatus());
            throw new IllegalStateException("trade status error");
        }

        //更新时长订单状态
        readTimeTradeService.updateReadTimeTradeAsPaid(trade.getTradeId(), payTime);
        paymentService.addPayment(payment);

        long userId = trade.getUserId();
        String relatedId = String.valueOf(trade.getTradeId());
        String deviceId = trade.getDeviceId();

        //添加阅读时长
        int gainWay = ReadTimeGainWay.BUY.getIntValue();
        long nowTime = System.currentTimeMillis();
        String platform = trade.getPlatform();
        addDeadLineReadTime(userId, trade.getDays(), gainWay, nowTime, relatedId, platform, deviceId);

        //模拟充值消费
        //iphone和android隔离，iphone钱包流水只来自苹果iap方式，android钱包流水只来自非苹果iap方式，方便结算系统进行统计
        String balancePlatform = ClientPlatform.ANDROID.getStringValue();
        if (trade.getPayMethod().getPayPlatform() == PayPlatform.APPLE) {
            balancePlatform = ClientPlatform.IPHONE.getStringValue();
        }
        UserBalanceGainWay balanceGainWay =
                trade.isWithhold() ? UserBalanceGainWay.PAY_READ_TIME_WITHHOLD : UserBalanceGainWay.PAY_READ_TIME;
        long goodId = trade.getGoodId();
        localUserBalanceService.addUserBalance(userId, trade.getMoney(), balanceGainWay.getIntValue(), relatedId,
                                               balanceGainWay.getDescription(), balancePlatform, deviceId, goodId);
        localUserBalanceService.addUserBalance(userId, -trade.getMoney(), balanceGainWay.getIntValue(), relatedId,
                                               balanceGainWay.getDescription(), balancePlatform, deviceId, goodId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void addDeadLineReadTime(long userId, int days, int gainWay, long nowTime, String relatedId, String platform,
                                    String deviceId) {
        if (days > 0) {
            ExpireReadTime expireReadTime = expireReadTimeService.getExpireReadTime(userId, false);
            long startTime = 0;
            if (expireReadTime != null && expireReadTime.getExpireTime() > nowTime) {
                startTime = expireReadTime.getExpireTime();
            } else {
                //23点前购买算一天，23点后购买当天不算
                DateTime dateTime = new DateTime(nowTime);
                startTime = dateTime.withMillisOfDay(0).getMillis();
                if (dateTime.getHourOfDay() >= 23) {
                    days++;
                }
            }
            long endTime = startTime + days * DateUtils.MILLIS_PER_DAY;
            addDeadLineReadTime(userId, platform, deviceId, nowTime, gainWay, relatedId, startTime, endTime,
                                expireReadTime);
        } else if (days < 0) {
            throw new UnsupportedOperationException();
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void takeBackDeadLineReadTime(long userId, int days, int gainWay, long nowTime, String relatedId,
                                         String platform, String deviceId) {
        if (days > 0) {
            ExpireReadTime expireReadTime = expireReadTimeService.getExpireReadTime(userId, false);
            if (expireReadTime == null) {
                throw new IllegalStateException("can not take back: expireReadTime not exist");
            }
            long startTime = expireReadTime.getExpireTime();
            long endTime = startTime - days * DateUtils.MILLIS_PER_DAY;
            addDeadLineReadTime(userId, platform, deviceId, nowTime, gainWay, relatedId, startTime, endTime,
                                expireReadTime);
        } else if (days < 0) {
            throw new UnsupportedOperationException();
        }
    }

    @SuppressWarnings("deprecation")
    private void addDeadLineReadTime(long userId, String platform, String deviceId, long nowTime, int gainWay,
                                     String relatedId, long startTime, long endTime, ExpireReadTime expireReadTime) {
        ReadTimeType type = ReadTimeType.DEAD_LINE;
        ReadTime readTime = ReadTime
                .newInstance(userId, platform, deviceId, nowTime, gainWay, type, relatedId, 0, startTime, endTime);
        localReadTimeService.addReadTime(readTime);

        long newExpireTime = endTime;
        expireReadTimeService.updateExpireReadTime(userId, newExpireTime, expireReadTime);
    }

    /**
     * 构造IAP方式购买时长成功时发送的消息，用于发送通知消息
     */
    public Map<String, Object> buildIapReadTimePaidMessage(long userId, List<String> transactionIds) {
        List<Long> tradeIds = new ArrayList<Long>();
        if (CollectionUtils.isNotEmpty(transactionIds)) {
            List<Payment> payments = paymentService.getPayments(PayPlatform.APPLE, transactionIds);
            for (Payment payment : payments) {
                tradeIds.add(payment.getTradeId());
            }
        }

        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
        map.put("tradeIds", tradeIds);
        return map;
    }

    @Transactional(rollbackFor = Exception.class)
    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                 routingKey = "apple-iap-readtimetrade.paid",
                 body = "#thisObject.buildIapReadTimePaidMessage(#userId, #returnValue)")
    public List<String> addIapTrades(long userId, ItunesService.ReceiptInfo receiptInfo, String platform,
                                     String deviceId, String channelId, String ip, String inspireToken) {
        List<String> lockKeys = new ArrayList<String>();
        try {
            //只在单笔消费下有效
            if (!receiptInfo.isSingle()) {
                inspireToken = null;
            }
            List<ItunesService.PurchaseInfo> infos = getPurchaseInfos(receiptInfo, false);
            List<String> successTransactionIds = new ArrayList<>(infos.size());
            for (ItunesService.PurchaseInfo info : infos) {
                if (addIapTrade(userId, info, platform, deviceId, channelId, ip, lockKeys, inspireToken)) {
                    successTransactionIds.add(info.getTransactionId());
                }
            }

            checkRestore(infos, platform, deviceId, ip);
            checkMiss(userId, getPurchaseInfos(receiptInfo, true));

            return successTransactionIds;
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

    private void checkMiss(long userId, List<ItunesService.PurchaseInfo> infos) {
        Set<String> unis = new HashSet<>(infos.size());
        for (ItunesService.PurchaseInfo info : infos) {
            unis.add(info.getUni());
        }

        unis.removeAll(paymentService.retainExistUni(PayPlatform.APPLE, unis));
        if (!unis.isEmpty()) {
            for (ItunesService.PurchaseInfo info : infos) {
                if (unis.contains(info.getUni())) {
                    logger.warn("miss purchase info, userId:{}, purchase info:{}", userId, info.toJsonString());
                }
            }
        }
    }

    private List<ItunesService.PurchaseInfo> getPurchaseInfos(ItunesService.ReceiptInfo receiptInfo, boolean all) {
        List<ItunesService.PurchaseInfo> infos = new ArrayList<>();
        if (receiptInfo.isSingle()) {
            /**
             * 如果是单笔凭证
             * 非续订类型没有latestReceiptInfo信息
             * 续订类型会有latestReceiptInfo信息，每次都取最新的(续订未到期切换套餐客户端也会提交凭证[currentReceiptInfo]，实际上交易未发生，这个时候使用currentReceiptInfo的话会有问题)
             */
            boolean added = false;
            ItunesService.SingleReceiptInfo singleReceiptInfo = (ItunesService.SingleReceiptInfo) receiptInfo;
            if (singleReceiptInfo.hasLatestInfo()) {
                infos.add(singleReceiptInfo.getLatestReceiptInfo());
                added = true;
            }
            if (singleReceiptInfo.hasLatestExpiredInfo() && (all || !added)) {
                infos.add(singleReceiptInfo.getLatestExpiredReceiptInfo());
                added = true;
            }
            if (all || !added) {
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

        infos.removeIf(info -> !info.isReadTimeTrade());
        return infos;
    }

    private boolean addIapTrade(long userId, ItunesService.PurchaseInfo purchaseInfo, String platform, String deviceId,
                                String channelId, String ip, List<String> lockKeys, String inspireToken) {
        String uni = purchaseInfo.getUni();
        SqlQuery sqlQuery = new SqlQuery().whereEquals("PayPlatform", PayPlatform.APPLE).andEquals("Uni", uni);
        if (paymentService.countBySqlQuery(sqlQuery) > 0) {
            // logger.warn("payment exists, purchaseInfo:{}", purchaseInfo.toJsonString());
            return false;
        }

        sqlQuery = new SqlQuery().whereEquals("PayPlatform", PayPlatform.APPLE)
                                 .andEquals("TransactionId", purchaseInfo.getTransactionId());
        if (paymentService.countBySqlQuery(sqlQuery) > 0) {
            // logger.warn("payment exists, purchaseInfo:{}", purchaseInfo.toJsonString());
            return false;
        }

        ReadTimeGood good = readTimeGoodService.getGood(purchaseInfo);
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
            IapBind iapBind = iapBindService.getIapBind(originalTransactionId);
            if (iapBind != null) {
                //如果已经绑定，则判断绑定的设备和提交凭证的设备是否一致，如果不一致，判定为其他设备找回，这种情况不处理(客户端1.7.5版本开始直接绑定在提交的账号，不做设备校验)
                // if (StringUtils.isNotBlank(deviceId)) {
                //     long deviceUserId = userAccountService.getDeviceUserId(deviceId);
                //     if (iapBind.getBindUserId() != deviceUserId) {
                //         return false;
                //     }
                // }
                userId = iapBind.getBindUserId();
                if (purchaseInfo.getExpireTime() > iapBind.getExpireTime()) {
                    iapBindService.updateExpireTime(iapBind, purchaseInfo.getExpireTime());
                }
            } else {
                //如果还未绑定过，则绑定到当前设备账号(客户端1.7.5版本开始直接绑定在提交的账号)
                // userId = 0;
                // if (StringUtils.isNotBlank(deviceId)) {
                //     userId = userAccountService.getDeviceUserId(deviceId);
                // }
                if (userId <= 0) {
                    logger.warn("userId <= 0, purchaseInfo:{}, deviceId:{}", purchaseInfo.toJsonString(), deviceId);
                    return false;
                }
                iapBindService.bindUserId(originalTransactionId, userId, purchaseInfo.getExpireTime());
            }
        }

        if (userId <= 0) {
            logger.warn("userId <= 0");
            return false;
        }

        String lockKey = keyMaker.make("iapTransactionLock", uni);
        if (!nkvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.warn("transaction is in updating, purchaseInfo:{}, userId:{}", purchaseInfo.toJsonString(), userId);
            return false;
        }
        lockKeys.add(lockKey);

        PayMethod payMethod = purchaseInfo.isSandbox() ? PayMethod.APPLE_IAP_SANDBOX : PayMethod.APPLE_IAP;
        ReadTimeTrade trade = ReadTimeTrade.newInstance(userId, good, payMethod, platform, deviceId, channelId, ip);
        //对于不是试用也不是促销期内的订单，则生成的订单金额使用原价
        if (!purchaseInfo.isTrialPeriod() && !purchaseInfo.isInIntroOfferPeriod()) {
            trade.setMoney(good.getOriginalMoney());
        }
        readTimeTradeService.addReadTimeTrade(trade);

        Payment payment = Payment.newInstance(trade, purchaseInfo);
        updateReadTimeTradeAsPaid(trade, payment, purchaseInfo.getPayTime());

        //支付激励
        if (StringUtils.isNotBlank(inspireToken)) {
            PayInspire payInspire = payInspireService.getInspire(userId, inspireToken);
            if (payInspire != null && !payInspire.isUsed()) {
                if (good.getDays() == readTimeGoodService.getGood(payInspire.getGoodId()).getDays()) {
                    payInspireService.useInspire(userId, inspireToken, trade.getTradeNo(), payInspire);
                }
            }
        }

        return true;
    }

    private void checkRestore(List<ItunesService.PurchaseInfo> infos, String platform, String deviceId, String ip) {
        //苹果服务器续订回调可能存在这种情况
        if (deviceId == null) {
            return;
        }

        Set<String> originalTransactionIds = new HashSet<>();
        for (ItunesService.PurchaseInfo info : infos) {
            if (info.isRenewableTransaction()) {
                originalTransactionIds.add(info.getOriginalTransactionId());
            }
        }

        if (originalTransactionIds.isEmpty()) {
            return;
        } else if (originalTransactionIds.size() > 1) {
            //理论上不会超过1，这里只考虑只有一个订阅分组的情况
            logger.error("many renewable group find");
            return;
        }

        long deviceUserId = userAccountService.getDeviceUserId(deviceId);
        if (deviceUserId <= 0) {
            logger.warn("device user not exists, deviceId:{}", deviceId);
            return;
        }

        String originalTransactionId = originalTransactionIds.iterator().next();
        IapBind iapBind = iapBindService.getIapBind(originalTransactionId);
        if (iapBind == null) {
            logger.error("iap bind not exists, originalTransactionId:{}, deviceId:{}", originalTransactionId, deviceId);
            return;
        }

        long bindUserId = iapBind.getBindUserId();
        if (deviceUserId == bindUserId) {
            return;
        }

        Set<Long> userIds = CollectionUtil.createSet(deviceUserId, bindUserId);
        Map<Long, ExpireReadTime> expireReadTimeMap = expireReadTimeService.getExpireReadTimes(userIds);

        long time = System.currentTimeMillis();
        ExpireReadTime deviceExpireReadTime = expireReadTimeMap.get(deviceUserId);
        long deviceExpireTime = deviceExpireReadTime == null ? 0 : deviceExpireReadTime.getExpireTime();
        if (deviceExpireTime < time) {
            deviceExpireTime = DateUtil.getDayZeroTime(time).getMillis();
        }

        ExpireReadTime bindExpireReadTime = expireReadTimeMap.get(bindUserId);
        long bindExpireTime = bindExpireReadTime == null ? 0 : bindExpireReadTime.getExpireTime();
        if (bindExpireTime <= deviceExpireTime) {
            return;
        }

        long startTime = deviceExpireTime;
        long endTime = bindExpireTime;
        int gainWay = ReadTimeGainWay.IAP_RESTORE.getIntValue();
        String relatedId = originalTransactionId;
        addDeadLineReadTime(deviceUserId, platform, deviceId, time, gainWay, relatedId, startTime, endTime,
                            deviceExpireReadTime);
    }

    @Transactional(rollbackFor = Exception.class)
    public void transferExpireReadTimes(long fromUserId, long toUserId) {
        if (fromUserId == toUserId) {
            throw new IllegalArgumentException("fromUserId = toUserId");
        }

        if (propertiesService.get(fromUserId, PropertyName.TRANSFER_EXPIRE_READ_TIME) != null) {
            return;
        }

        List<IapBind> iapBinds = iapBindService.getIapBinds(fromUserId);
        for (IapBind iapBind : iapBinds) {
            iapBindService.unbindUserId(iapBind.getTransactionId());
            iapBindService.bindUserId(iapBind.getTransactionId(), toUserId, iapBind.getExpireTime());
        }

        Set<Long> userIds = CollectionUtil.createSet(fromUserId, toUserId);
        Map<Long, ExpireReadTime> expireReadTimeMap = expireReadTimeService.getExpireReadTimes(userIds);

        long time = System.currentTimeMillis();
        ExpireReadTime fromExpireReadTime = expireReadTimeMap.get(fromUserId);
        long fromExpireTime = fromExpireReadTime == null ? 0 : fromExpireReadTime.getExpireTime();
        if (fromExpireTime < time) {
            propertiesService.set(fromUserId, PropertyName.TRANSFER_EXPIRE_READ_TIME, "true");
            return;
        }

        ExpireReadTime toExpireReadTime = expireReadTimeMap.get(toUserId);
        long toExpireTime = toExpireReadTime == null ? 0 : toExpireReadTime.getExpireTime();
        if (fromExpireTime <= toExpireTime) {
            propertiesService.set(fromUserId, PropertyName.TRANSFER_EXPIRE_READ_TIME, "true");
            return;
        }

        long startTime = fromExpireTime;
        long endTime = new DateTime(time).plusDays(1).withMillisOfDay(0).getMillis();
        String platform = ClientPlatform.CLIENT.getStringValue();
        String relatedId = String.valueOf(toUserId);
        addDeadLineReadTime(fromUserId, platform, null, time, ReadTimeGainWay.TRANSFER_OUT.getIntValue(), relatedId,
                            startTime, endTime, fromExpireReadTime);

        startTime = toExpireTime;
        if (startTime < time) {
            startTime = new DateTime(time).withMillisOfDay(0).getMillis();
        }
        endTime = fromExpireTime;
        relatedId = String.valueOf(fromUserId);
        addDeadLineReadTime(toUserId, platform, null, time, ReadTimeGainWay.TRANSFER_IN.getIntValue(), relatedId,
                            startTime, endTime, toExpireReadTime);

        propertiesService.set(fromUserId, PropertyName.TRANSFER_EXPIRE_READ_TIME, "true");
    }
}
