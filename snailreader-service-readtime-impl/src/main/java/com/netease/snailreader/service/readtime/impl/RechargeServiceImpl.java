package com.netease.snailreader.service.readtime.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.RechargeService;
import com.netease.snailreader.service.readtime.api.entity.pay.PayInfo;
import com.netease.snailreader.service.readtime.api.entity.pay.RechargeGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.service.RechargeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.RechargeTradeService;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.entity.RechargeTrade;

/**
 * @author baizhichao
 */
@Service
public class RechargeServiceImpl extends PaySupport implements RechargeService {

    @Autowired
    private RechargeGoodService rechargeGoodService;

    @Autowired
    private RechargeTradeService rechargeTradeService;

    @Override
    public List<RechargeGood> getGoods() throws ReadTimeServiceException {
        return rechargeGoodService.getGoods();
    }

    @Override
    public RechargeGood getGood(long goodId) throws ReadTimeServiceException {
        return rechargeGoodService.getGood(goodId);
    }

    @Override
    public PayInfo getPayParams(long userId, RechargeGood good, String payMethod, String clientPlatform,
                                String deviceId, String channelId, String ip, String notifyUrl,
                                Map<String, String> extraMap) throws ReadTimeServiceException {
        RechargeTrade trade = newRechargeTrade(userId, good, payMethod, clientPlatform, deviceId, channelId, ip);
        return getPayParams(trade, notifyUrl, extraMap);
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
}
