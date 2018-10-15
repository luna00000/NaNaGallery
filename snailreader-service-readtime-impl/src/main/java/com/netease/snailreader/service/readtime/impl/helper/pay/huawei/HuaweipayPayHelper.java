package com.netease.snailreader.service.readtime.impl.helper.pay.huawei;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.pay.huawei.HuaweipayPay;
import com.netease.snailreader.common.component.pay.huawei.IHuaweipayConfig;
import com.netease.snailreader.service.readtime.api.entity.pay.Good;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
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
    public Object getPayParams(PayTrade trade, Good good, String notifyUrl,
                               Map<String, String> extraMap) throws Exception {
        String tradeNo = trade.getPlatformTradeNo();
        long tradeTime = trade.getTradeTime();
        int moneyInCents = trade.getTradeMoneyInCents();
        String goodsName = HuaweipayConstants.GOODS_NAME;
        IHuaweipayConfig config = (IHuaweipayConfig) trade.getPayMethod().getPayConfig();
        if (trade.getPayMethod() == PayMethod.HUAWEI_PRODUCT) {
            if (extraMap == null) {
                extraMap = new HashMap<>();
            }
            extraMap.put("serviceCatalog", "X5");
            extraMap.put("extReserved", HuaweipayNotify.HUAWEI_EXT_PRODUCT_SIGN);
            return huaweipayPay.getProductPayParams(config, good.getItunesId(), tradeNo, notifyUrl, extraMap);
        } else {
            return huaweipayPay
                    .getPayParams(config, goodsName, goodsName, tradeNo, tradeTime, moneyInCents, notifyUrl, null);
        }
    }

    @Override
    public String getPayUrl(PayTrade trade, String notifyUrl, String returnUrl,
                            Map<String, String> extraMap) throws Exception {
        throw new UnsupportedOperationException();
    }
}
