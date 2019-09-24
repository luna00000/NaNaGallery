package com.netease.snailreader.service.readtime.impl.helper.pay.xiaomi;

import java.util.Map;

import com.netease.snailreader.common.component.pay.xiaomi.AbstractXiaomipayNotify;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayPlatformSource;

/**
 * @author baizhichao
 */
public class XiaomipayNotify extends AbstractXiaomipayNotify implements PayPlatformSource {

    public XiaomipayNotify(Map<String, String> params) {
        super(params);
    }

    @Override
    protected String getAppSecret() {
        return XiaomipayConfig.SDK.getAppSecret();
    }

    @Override
    public PayPlatform getPayPlatform() {
        return PayPlatform.XIAOMI;
    }
}
