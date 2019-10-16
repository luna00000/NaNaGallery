package com.netease.snailreader.service.readtime.impl.helper.pay.huawei;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.pay.huawei.HuaweipayPay;
import com.netease.snailreader.common.component.pay.huawei.HuaweipayRequest;
import com.netease.snailreader.common.component.pay.huawei.IHuaweipayConfig;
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
        String goodsName = HuaweipayConstants.GOODS_NAME;
        IHuaweipayConfig config = (IHuaweipayConfig) trade.getPayMethod().getPayConfig();
        HuaweipayRequest request = new HuaweipayRequest().setConfig(config).setTradeNo(trade.getPlatformTradeNo())
                                                         .setUrl(notifyUrl);
        if (extraMap == null) {
            extraMap = new HashMap<>();
        }
        // extReserved 不为空时会在支付回调中返回
        if (trade.getPayMethod() == PayMethod.HUAWEI_PRODUCT) {
            extraMap.put("extReserved", HuaweipayNotify.HUAWEI_EXT_PRODUCT_SIGN);
            extraMap.put("serviceCatalog", "X5");
            request.setProductNo(good.getItunesId()).setExtraMap(extraMap);
            return huaweipayPay.getProductPayParams(request);
        } else {
            extraMap.put("extReserved", HuaweipayNotify.HUAWEI_EXT_GZ_SIGN);
            request.setProductName(goodsName).setTradeTime(trade.getTradeTime()).setProductDesc(goodsName)
                   .setMoneyInCents(trade.getTradeMoneyInCents()).setExtraMap(extraMap);
            return huaweipayPay.getPayParams(request);
        }
    }

    @Override
    public Object getPayParams(MallPayRequest payRequest, PayMethod payMethod) {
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
