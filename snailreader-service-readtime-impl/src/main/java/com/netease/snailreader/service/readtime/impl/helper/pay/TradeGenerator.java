package com.netease.snailreader.service.readtime.impl.helper.pay;

import com.netease.snailreader.service.readtime.api.entity.pay.PayRequest;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
import com.netease.snailreader.service.readtime.impl.constant.TradeType;

/**
 * @author xuqiang
 * @since 2019-07-11
 */
public interface TradeGenerator {

    boolean isSupportedType(TradeType tradeType);

    PayTrade newTrade(PayRequest request);
}
