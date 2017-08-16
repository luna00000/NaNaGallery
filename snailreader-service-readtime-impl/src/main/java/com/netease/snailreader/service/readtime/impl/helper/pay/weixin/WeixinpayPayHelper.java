package com.netease.snailreader.service.readtime.impl.helper.pay.weixin;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.pay.weixin.IWeixinpayConfig;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayPay;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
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
    public boolean support(PayMethod payMethod) {
        return payMethod.getPayPlatform() == PayPlatform.WEIXINPAY;
    }

    @Override
    public Object getPayParams(ReadTimeTrade trade, String notifyUrl, Map<String, String> extraMap) throws Exception {
        String tradeNo = trade.getTradeNo();
        int moneyInCents = trade.getMoney();
        String ip = trade.getIp();
        String body = WeixinpayConstants.BODY;
        IWeixinpayConfig config = (IWeixinpayConfig) trade.getPayMethod().getPayConfig();
        if (config.getPayType() == IWeixinpayConfig.PayType.APP) {
            return weixinpayPay.getAppPayParams(config, tradeNo, moneyInCents, ip, body, notifyUrl, extraMap);
        } else if (config.getPayType() == IWeixinpayConfig.PayType.JSAPI) {
            String openId = extraMap.remove("openId");
            return weixinpayPay.getJsapiParams(config, openId, tradeNo, moneyInCents, ip, body, notifyUrl, extraMap);
        }
        throw new UnsupportedOperationException();
    }

    @Override
    public String getPayUrl(ReadTimeTrade trade, String notifyUrl, String returnUrl,
                            Map<String, String> extraMap) throws Exception {
        String tradeNo = trade.getTradeNo();
        int moneyInCents = trade.getMoney();
        String ip = trade.getIp();
        String body = WeixinpayConstants.BODY;
        IWeixinpayConfig config = (IWeixinpayConfig) trade.getPayMethod().getPayConfig();
        return weixinpayPay.getCodePayUrl(config, tradeNo, moneyInCents, ip, body, notifyUrl, extraMap);
    }
}
