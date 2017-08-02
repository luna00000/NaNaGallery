package com.netease.snailreader.service.readtime.impl.helper.pay.huawei;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.pay.huawei.HuaweipayPay;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeTrade;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayHelper;

/**
 * @author baizhichao
 */
@Service
public class HuaweipayPayHelper implements PayHelper {

    @Autowired
    private HuaweipayPay huaweipayPay;

    @Override
    public boolean support(String payMethod) {
        return PayMethod.HUAWEI_IAP.is(payMethod);
    }

    @Override
    public Object getAppPayParams(ReadTimeTrade trade, String notifyUrl) throws Exception {
        HuaweipayConfig config = HuaweipayConfig.IAP;
        String tradeNo = trade.getTradeNo();
        long tradeTime = trade.getCreateTime();
        int moneyInCents = trade.getMoney();
        String goodsName = HuaweipayConstants.GOODS_NAME;
        return huaweipayPay
                .getPayParams(config, goodsName, goodsName, tradeNo, tradeTime, moneyInCents, notifyUrl, null);
    }
}
