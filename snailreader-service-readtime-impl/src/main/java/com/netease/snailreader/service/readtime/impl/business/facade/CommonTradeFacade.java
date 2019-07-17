package com.netease.snailreader.service.readtime.impl.business.facade;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.message.SendMessage;
import com.netease.snailreader.service.readtime.impl.business.service.CommonTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserBalanceService;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.constant.TradeType;
import com.netease.snailreader.service.readtime.impl.constant.UserBalanceGainWay;
import com.netease.snailreader.service.readtime.impl.entity.trade.CommonTrade;

/**
 * @author xuqiang
 * @since 2019-07-17
 */
@Service
public class CommonTradeFacade {

    @Autowired
    private CommonTradeService commonTradeService;

    @Autowired
    private LocalUserBalanceService localUserBalanceService;

    @Transactional
    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE, routingKey = "commontrade.paid", body = "#trade.id")
    public void updateCommonTradeAsPaid(CommonTrade trade, String transactionId, long payTime) {
        commonTradeService.updateCommonTradeAsPaid(trade, transactionId, payTime);
        UserBalanceGainWay balanceGainWay = UserBalanceGainWay.ACTIVITY_PAY;
        long goodId = trade.getGoodId();
        long userId = trade.getUserId();
        int money = trade.getTotalMoney();
        String relatedId = String.valueOf(trade.getId());
        String platform = trade.getPlatform();
        String desc = balanceGainWay.getDescription();
        if (trade.getTradeType() == TradeType.BOOK_REVIEW_COURSE) {
            desc = "购买付费课程";
        }
        // 模拟充值流水
        localUserBalanceService.addUserBalance(userId, money, balanceGainWay.getIntValue(), relatedId, desc, platform,
                                               trade.getDeviceId(), goodId);
        localUserBalanceService.addUserBalance(userId, -money, balanceGainWay.getIntValue(), relatedId, desc, platform,
                                               trade.getDeviceId(), goodId);
    }
}
