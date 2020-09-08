package com.netease.snailreader.service.readtime.impl;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.apache.dubbo.config.annotation.Service;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.service.readtime.api.RechargeService;
import com.netease.snailreader.service.readtime.api.entity.pay.PayInfo;
import com.netease.snailreader.service.readtime.api.entity.pay.RechargeGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserBalanceService;
import com.netease.snailreader.service.readtime.impl.business.service.RechargeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.RechargeTradeRefundService;
import com.netease.snailreader.service.readtime.impl.business.service.RechargeTradeService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.UserBalanceGainWay;
import com.netease.snailreader.service.readtime.impl.entity.trade.RechargeTrade;
import com.netease.snailreader.service.readtime.impl.entity.RechargeTradeRefund;

/**
 * @author baizhichao
 */
@Service
public class RechargeServiceImpl extends PaySupport implements RechargeService {

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private RechargeGoodService rechargeGoodService;

    @Autowired
    private RechargeTradeService rechargeTradeService;

    @Autowired
    private RechargeTradeRefundService rechargeTradeRefundService;

    @Autowired
    private LocalUserBalanceService localUserBalanceService;

    @Override
    public List<RechargeGood> getGoods() throws ReadTimeServiceException {
        return rechargeGoodService.getAvailableGoods();
    }

    @Override
    public RechargeGood getGood(long goodId) throws ReadTimeServiceException {
        return rechargeGoodService.getGood(goodId);
    }

    @Override
    public Map<Long, RechargeGood> getGoodMap(Collection<Long> goodIds) {
        return rechargeGoodService.getGoodMap(goodIds);
    }

    @Override
    public PayInfo getPayParams(long userId, RechargeGood good, String payMethod, String clientPlatform,
                                String deviceId, String channelId, String ip, String notifyUrl,
                                Map<String, String> extraMap) throws ReadTimeServiceException {
        RechargeTrade trade = newRechargeTrade(userId, good, payMethod, clientPlatform, deviceId, channelId, ip);
        return getPayParams(trade, good, notifyUrl, extraMap);
    }

    @Override
    public PayInfo getPayUrl(long userId, RechargeGood good, String payMethod, String clientPlatform, String deviceId,
                             String channelId, String ip, String notifyUrl, String returnUrl,
                             Map<String, String> extraMap) throws ReadTimeServiceException {
        RechargeTrade trade = newRechargeTrade(userId, good, payMethod, clientPlatform, deviceId, channelId, ip);
        return getPayUrl(trade, notifyUrl, returnUrl, extraMap);
    }

    private RechargeTrade newRechargeTrade(long userId, RechargeGood good, String payMethod, String clientPlatform,
                                           String deviceId, String channelId, String ip) {
        PayMethod payMethodEnum = parsePayMethod(payMethod);
        RechargeTrade trade = RechargeTrade
                .newInstance(userId, good, payMethodEnum, clientPlatform, deviceId, channelId, ip);
        try {
            rechargeTradeService.addRechargeTrade(trade);
        } catch (Exception e) {
            logger.error("add recharge trade error", e);
            throw new ReadTimeServiceException(e);
        }
        return trade;
    }

    @Override
    public void confirmRefund(final long refundId, final long rechargeId,
                              final long userId) throws ReadTimeServiceException {
        final RechargeTradeRefund refund = rechargeTradeRefundService.getRefund(refundId);
        if (refund.getRechargeId() != rechargeId || refund.getUserId() != userId) {
            throw new IllegalArgumentException("the param mismatch of the refund");
        }

        final RechargeTrade trade = rechargeTradeService.getTradeByRechargeId(rechargeId);
        if (trade == null) {
            throw new IllegalArgumentException("can not find rechargeTrade of " + rechargeId);
        }

        transactionSupport.doWithTransaction(new Runnable() {
            @SuppressWarnings("deprecation")
            @Override
            public void run() {
                rechargeTradeRefundService.finishRefund(refundId);
                rechargeTradeService.updateRechargeTradeAsRefund(rechargeId);

                int gainMoney = -refund.getMoney();
                UserBalanceGainWay gainWay = UserBalanceGainWay.RECHARGE_REFUND;
                String relatedId = String.valueOf(refundId);
                String platform = trade.getPlatform();
                String deviceId = trade.getDeviceId();
                localUserBalanceService
                        .addUserBalance(userId, gainMoney, gainWay.getIntValue(), relatedId, gainWay.getDescription(),
                                        platform, deviceId, trade.getRechargeGoodId());
            }
        });
    }
}
