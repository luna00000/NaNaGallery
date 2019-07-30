package com.netease.snailreader.service.readtime.impl.business.message.listener.pay;

import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.entity.PayInspire;
import com.netease.snailreader.service.readtime.impl.entity.RefundTrade;

/**
 * @author xuqiang
 * @since 2019-03-28
 */
public interface PayMessageListener {

    void refund(RefundTrade refundTrade, PayMethod payMethod, int totalMoney);

    void onPayInspireUsed(PayInspire payInspire);
}
