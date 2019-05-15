package com.netease.snailreader.service.readtime.impl.helper.pay.weixin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.netease.snailreader.common.component.pay.weixin.AbstractWeixinpayNotify;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayCore;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayPlatformSource;

/**
 * @author baizhichao
 */
public class WeixinpayNotify extends AbstractWeixinpayNotify implements PayPlatformSource {

    private Set<String> apiKeys = new HashSet<>();

    public WeixinpayNotify(String xml) {
        super(xml);
        for (WeixinpayConfig config : WeixinpayConfig.values()) {
            apiKeys.add(config.getApiKey());
        }
    }

    @Override
    public boolean validateSign() {
        Map<String, String> map = new HashMap<String, String>(getParams());
        String sign = map.remove("sign");
        for (String apiKey : apiKeys) {
            if (sign.equals(WeixinpayCore.sign(map, apiKey))) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected String getApiKey(String tradeType) {
        throw new IllegalStateException();
    }

    @Override
    public PayPlatform getPayPlatform() {
        return PayPlatform.WEIXINPAY;
    }
}
