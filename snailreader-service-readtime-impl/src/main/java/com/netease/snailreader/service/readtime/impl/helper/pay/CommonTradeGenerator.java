package com.netease.snailreader.service.readtime.impl.helper.pay;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.entity.pay.PayRequest;
import com.netease.snailreader.service.readtime.impl.business.service.CommonTradeService;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
import com.netease.snailreader.service.readtime.impl.constant.TradeType;
import com.netease.snailreader.service.readtime.impl.entity.trade.CommonTrade;

/**
 * @author xuqiang
 * @since 2019-07-11
 */
@Order
@Service
public class CommonTradeGenerator implements TradeGenerator {

    @Autowired
    private CommonTradeService commonTradeService;

    @Override
    public boolean isSupportedType(TradeType tradeType) {
        return true;
    }

    @Override
    public PayTrade newTrade(PayRequest request) {
        CommonTrade trade = CommonTrade.newCommonTrade(request);
        commonTradeService.add(trade);
        return trade;
    }
}
