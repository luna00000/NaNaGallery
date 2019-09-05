package com.netease.snailreader.service.readtime.impl.helper.pay.xiaomi;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.pay.xiaomi.XiaomipayPay;
import com.netease.snailreader.common.component.pay.xiaomi.XiaomipayRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.Good;
import com.netease.snailreader.service.readtime.api.entity.pay.MallPayRequest;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
import com.netease.snailreader.service.readtime.impl.entity.RefundTrade;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardCashOutTrade;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayHelper;

/**
 * @author baizhichao
 */
@Service
public class XiaomipayPayHelper implements PayHelper {
    @Override
    public boolean support(PayMethod payMethod) {
        return payMethod.getPayPlatform() == PayPlatform.XIAOMI;
    }

    @Override
    public Object getPayParams(PayTrade trade, Good good, String notifyUrl,
                               Map<String, String> extraMap) throws Exception {
        XiaomipayRequest request = new XiaomipayRequest();
        request.setConfig(XiaomipayConfig.SDK).setTradeNo(trade.getPlatformTradeNo())
               .setMoneyInCents(trade.getTradeMoneyInCents()).setUserInfo(String.valueOf(trade.getUserId()));
        return XiaomipayPay.getPayParams(request);
    }

    @Override
    public Object getPayParams(MallPayRequest payRequest, PayMethod payMethod) throws Exception {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getPayUrl(PayTrade trade, String notifyUrl, String returnUrl,
                            Map<String, String> extraMap) throws Exception {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean refund(RefundTrade refundTrade, PayMethod payMethod, int totalMoney) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remit(UserRewardCashOutTrade cashOutTrade, PayMethod payMethod, String realName, String operator) {
        throw new UnsupportedOperationException();
    }
}
