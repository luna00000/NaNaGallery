package com.netease.snailreader.service.readtime.impl.helper.pay.weixin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.pay.weixin.WeixinpayPay;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeTrade;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayHelper;

/**
 * @author baizhichao
 */
@Service
public class WeixinpayPayHelper implements PayHelper {

    @Autowired
    private WeixinpayPay weixinpayPay;

    @Override
    public boolean support(String payMethod) {
        return PayMethod.WEIXINPAY_SDK.is(payMethod);
    }

    @Override
    public Object getAppPayParams(ReadTimeTrade trade, String notifyUrl) throws Exception {
        WeixinpayConfig config = WeixinpayConfig.APP;
        String tradeNo = trade.getTradeNo();
        int moneyInCents = trade.getMoney();
        String ip = trade.getIp();
        String body = WeixinpayConstants.BODY;
        return weixinpayPay.getAppPayParams(config, tradeNo, moneyInCents, ip, body, notifyUrl, null);
    }
}
