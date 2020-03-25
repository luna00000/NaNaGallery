package com.netease.snailreader.service.readtime.impl.business.facade;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.component.message.SendMessage;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.api.entity.pay.RechargeGood;
import com.netease.snailreader.service.readtime.impl.business.service.ItunesService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserBalanceService;
import com.netease.snailreader.service.readtime.impl.business.service.RechargeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.RechargePaymentService;
import com.netease.snailreader.service.readtime.impl.business.service.RechargeTradeService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.UserBalanceGainWay;
import com.netease.snailreader.service.readtime.impl.entity.RechargePayment;
import com.netease.snailreader.service.readtime.impl.entity.trade.RechargeTrade;

/**
 * @author baizhichao
 */
@Service
public class RechargeFacade {

    private static final Logger logger = LoggerFactory.getLogger(RechargeFacade.class);

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(RechargeFacade.class);

    @Autowired
    @Qualifier("redisKvService")
    private KvService kvService;

    @Autowired
    private RechargeTradeService rechargeTradeService;

    @Autowired
    private RechargePaymentService rechargePaymentService;

    @Autowired
    private LocalUserBalanceService localUserBalanceService;

    @Autowired
    private RechargeGoodService rechargeGoodService;

    /**
     * 构造充值成功时发送的消息，用于发送通知消息
     */
    public List<Long> buildRechargePaidMessage(RechargePayment payment) {
        List<Long> rechargeIds = new ArrayList<Long>();
        if (payment != null) {
            rechargeIds.add(payment.getRechargeId());
        }
        return rechargeIds;
    }

    @SuppressWarnings("deprecation")
    @Transactional(rollbackFor = Exception.class)
    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                 routingKey = "recharge.paid",
                 body = "#thisObject.buildRechargePaidMessage(#payment)")
    public void updateRechargeTradeAsPaid(RechargeTrade trade, RechargePayment payment, long payTime) {
        if (trade.getTradeStatus() != TradeStatus.UNPAID) {
            logger.error("unexpected trade status, rechargeNo:{}, tradeStatus:{}", trade.getRechargeNo(),
                         trade.getTradeStatus());
            throw new IllegalStateException("trade status error");
        }

        rechargeTradeService.updateRechargeTradeAsPaid(trade.getRechargeId(), payTime);
        rechargePaymentService.addPayment(payment);

        long userId = trade.getUserId();
        int gainMoney = trade.getMoney();
        int gainWay = UserBalanceGainWay.RECHARGE.getIntValue();
        String relatedId = String.valueOf(trade.getRechargeId());
        String description = UserBalanceGainWay.RECHARGE.getDescription();
        String platform = trade.getPlatform();
        String deviceId = trade.getDeviceId();
        long goodId = trade.getRechargeGoodId();
        localUserBalanceService
                .addUserBalance(userId, gainMoney, gainWay, relatedId, description, platform, deviceId, goodId);
    }

    /**
     * 构造IAP方式购买时长成功时发送的消息，用于发送通知消息
     */
    public Map<String, Object> buildIapRechargePaidMessage(long userId, List<String> transactionIds) {
        List<Long> rechargeIds = new ArrayList<Long>();
        if (CollectionUtils.isNotEmpty(transactionIds)) {
            List<RechargePayment> payments = rechargePaymentService.getPayments(PayPlatform.APPLE, transactionIds);
            for (RechargePayment payment : payments) {
                rechargeIds.add(payment.getRechargeId());
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
        map.put("rechargeIds", rechargeIds);
        return map;
    }

    @Transactional(rollbackFor = Exception.class)
    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                 routingKey = "apple-iap-recharge.paid",
                 body = "#thisObject.buildIapRechargePaidMessage(#userId, #returnValue)")
    public List<String> addIapTrades(long userId, ItunesService.ReceiptInfo receiptInfo, String platform,
                                     String deviceId, String channelId, String ip) {
        List<String> lockKeys = new ArrayList<String>();
        try {
            List<ItunesService.PurchaseInfo> infos = getPurchaseInfos(receiptInfo);
            List<String> successTransactionIds = new ArrayList<String>(infos.size());
            for (ItunesService.PurchaseInfo info : infos) {
                if (addIapTrade(userId, info, platform, deviceId, channelId, ip, lockKeys)) {
                    successTransactionIds.add(info.getTransactionId());
                }
            }
            return successTransactionIds;
        } catch (Exception e) {
            if (!lockKeys.isEmpty()) {
                for (int i = 0; i < 3; i++) {
                    if (kvService.removeMulti(lockKeys)) {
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
            infos.add(singleReceiptInfo.getCurrentReceiptInfo());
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

        for (Iterator<ItunesService.PurchaseInfo> it = infos.iterator(); it.hasNext(); ) {
            ItunesService.PurchaseInfo info = it.next();
            if (!info.isRechargeTrade()) {
                it.remove();
            }
        }
        return infos;
    }

    private boolean addIapTrade(long userId, ItunesService.PurchaseInfo purchaseInfo, String platform, String deviceId,
                                String channelId, String ip, List<String> lockKeys) {
        String uni = purchaseInfo.getUni();
        SqlQuery sqlQuery = new SqlQuery().whereEquals("PayPlatform", PayPlatform.APPLE).andEquals("Uni", uni);
        if (rechargePaymentService.countBySqlQuery(sqlQuery) > 0) {
            // logger.warn("payment exists, purchaseInfo:{}", purchaseInfo.toJsonString());
            return false;
        }

        sqlQuery = new SqlQuery().whereEquals("PayPlatform", PayPlatform.APPLE)
                                 .andEquals("TransactionId", purchaseInfo.getTransactionId());
        if (rechargePaymentService.countBySqlQuery(sqlQuery) > 0) {
            // logger.warn("payment exists, purchaseInfo:{}", purchaseInfo.toJsonString());
            return false;
        }

        RechargeGood good = rechargeGoodService.getGood(purchaseInfo);
        if (good == null) {
            logger.warn("can not find good, purchaseInfo:{}, userId:{}", purchaseInfo.toJsonString(), userId);
            return false;
        }

        if (userId <= 0) {
            logger.warn("userId <= 0");
            return false;
        }

        String lockKey = keyMaker.make("iapTransactionLock", uni);
        if (!kvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.warn("transaction is in updating, purchaseInfo:{}, userId:{}", purchaseInfo.toJsonString(), userId);
            return false;
        }
        lockKeys.add(lockKey);

        PayMethod payMethod = purchaseInfo.isSandbox() ? PayMethod.APPLE_IAP_SANDBOX : PayMethod.APPLE_IAP;
        RechargeTrade trade = RechargeTrade.newInstance(userId, good, payMethod, platform, deviceId, channelId, ip);
        rechargeTradeService.addRechargeTrade(trade);

        RechargePayment payment = RechargePayment.newInstance(trade, purchaseInfo);
        updateRechargeTradeAsPaid(trade, payment, purchaseInfo.getPayTime());

        return true;
    }
}
