package com.netease.snailreader.service.readtime.impl.helper.pay.huawei;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.pay.huawei.HuaweipayPay;
import com.netease.snailreader.common.component.pay.huawei.IHuaweipayConfig;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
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
    public boolean support(PayMethod payMethod) {
        return payMethod.getPayPlatform() == PayPlatform.HUAWEI;
    }

    @Override
    public Object getPayParams(ReadTimeTrade trade, String notifyUrl, Map<String, String> extraMap) throws Exception {
        String tradeNo = trade.getTradeNo();
        long tradeTime = trade.getCreateTime();
        int moneyInCents = trade.getMoney();
        String goodsName = HuaweipayConstants.GOODS_NAME;
        IHuaweipayConfig config = (IHuaweipayConfig) trade.getPayMethod().getPayConfig();
        return huaweipayPay
                .getPayParams(config, goodsName, goodsName, tradeNo, tradeTime, moneyInCents, notifyUrl, null);
    }

    @Override
    public String getPayUrl(ReadTimeTrade trade, String notifyUrl, String returnUrl,
                            Map<String, String> extraMap) throws Exception {
        throw new UnsupportedOperationException();
    }
}
