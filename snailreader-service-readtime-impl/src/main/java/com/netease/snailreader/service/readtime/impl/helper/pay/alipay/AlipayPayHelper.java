package com.netease.snailreader.service.readtime.impl.helper.pay.alipay;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.pay.alipay2.AlipayPay;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeTrade;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayHelper;

/**
 * @author baizhichao
 */
@Service
public class AlipayPayHelper implements PayHelper {

    @Autowired
    private AlipayPay alipayPay;

    @Override
    public boolean support(String payMethod) {
        return PayMethod.ALIPAY_SDK.is(payMethod);
    }

    @Override
    public Object getAppPayParams(ReadTimeTrade trade, String notifyUrl) throws Exception {
        AlipayConfig config = AlipayConfig.APP;
        String tradeNo = trade.getTradeNo();
        long tradeTime = trade.getCreateTime();
        int moneyInCents = trade.getMoney();
        String goodsName = AlipayConstants.GOODS_NAME;
        return alipayPay
                .getAppPayParams(config, goodsName, goodsName, tradeNo, tradeTime, moneyInCents, notifyUrl, null);
    }
}
