package com.netease.snailreader.service.readtime.impl.helper.pay.alipay;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.pay.alipay2.AlipayPay;
import com.netease.snailreader.common.component.pay.alipay2.IAlipayConfig;
import com.netease.snailreader.service.readtime.api.entity.pay.Good;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayHelper;

/**
 * @author baizhichao
 */
@Service
public class AlipayPayHelper implements PayHelper {

    @Autowired
    private AlipayPay alipayPay;

    @Override
    public boolean support(PayMethod payMethod) {
        return payMethod.getPayPlatform() == PayPlatform.ALIPAY;
    }

    @Override
    public Object getPayParams(PayTrade trade, Good good, String notifyUrl,
                               Map<String, String> extraMap) throws Exception {
        String tradeNo = trade.getPlatformTradeNo();
        long tradeTime = trade.getTradeTime();
        int moneyInCents = trade.getTradeMoneyInCents();
        String goodsName = AlipayConstants.GOODS_NAME;
        IAlipayConfig config = (IAlipayConfig) trade.getPayMethod().getPayConfig();
        if (trade.isWithhold()) {
            return alipayPay
                    .getAppContractPayParams(config, goodsName, goodsName, tradeNo, tradeTime, moneyInCents, notifyUrl,
                                             extraMap);
        } else {
            return alipayPay.getAppPayParams(config, goodsName, goodsName, tradeNo, tradeTime, moneyInCents, notifyUrl,
                                             extraMap);
        }
    }

    @Override
    public String getPayUrl(PayTrade trade, String notifyUrl, String returnUrl,
                            Map<String, String> extraMap) throws Exception {
        String tradeNo = trade.getPlatformTradeNo();
        long tradeTime = trade.getTradeTime();
        int moneyInCents = trade.getTradeMoneyInCents();
        String goodsName = AlipayConstants.GOODS_NAME;
        IAlipayConfig config = (IAlipayConfig) trade.getPayMethod().getPayConfig();
        return alipayPay.getPayUrl(config, goodsName, goodsName, tradeNo, tradeTime, moneyInCents, returnUrl, notifyUrl,
                                   extraMap);
    }
}
