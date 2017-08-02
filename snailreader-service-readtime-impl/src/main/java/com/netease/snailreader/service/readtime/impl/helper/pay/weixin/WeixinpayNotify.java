package com.netease.snailreader.service.readtime.impl.helper.pay.weixin;

import com.netease.snailreader.common.component.pay.weixin.AbstractWeixinpayNotify;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayPlatformSource;

/**
 * @author baizhichao
 */
public class WeixinpayNotify extends AbstractWeixinpayNotify implements PayPlatformSource {

    public WeixinpayNotify(String xml) {
        super(xml);
    }

    @Override
    protected String getApiKey(String tradeType) {
        WeixinpayConfig config = WeixinpayConfig.parse(tradeType);
        assert config != null;
        return config.getApiKey();
    }

    @Override
    public PayPlatform getPayPlatform() {
        return PayPlatform.WEIXINPAY;
    }
}
