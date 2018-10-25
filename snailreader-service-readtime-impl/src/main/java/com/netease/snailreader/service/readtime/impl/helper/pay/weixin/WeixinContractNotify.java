package com.netease.snailreader.service.readtime.impl.helper.pay.weixin;

import com.netease.snailreader.common.component.pay.weixin.AbstractWeixinContractNotify;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayPlatformSource;

/**
 * @author xuqiang
 */
public class WeixinContractNotify extends AbstractWeixinContractNotify implements PayPlatformSource {

    public WeixinContractNotify(String xml) {
        super(xml);
    }

    @Override
    protected String getApiKey() {
        return WeixinpayConfig.APP.getApiKey();
    }

    @Override
    public PayPlatform getPayPlatform() {
        return PayPlatform.WEIXINPAY;
    }
}
