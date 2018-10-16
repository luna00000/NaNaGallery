package com.netease.snailreader.service.readtime.impl.helper.pay.alipay;

import java.util.Map;

import com.netease.snailreader.common.component.pay.alipay2.AbstractAlipayNotify;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayPlatformSource;

/**
 * @author baizhichao
 */
public class AlipayNotify extends AbstractAlipayNotify implements PayPlatformSource {

    public AlipayNotify(Map<String, String> params) {
        super(params);
    }

    @Override
    protected String getPublicKey() {
        return AlipayConstants.ALIPAY_PUBLIC_KEY;
    }

    @Override
    protected String getPublicKey2() {
        return AlipayConstants.ALIPAY_PUBLIC_KEY2;
    }

    @Override
    public PayPlatform getPayPlatform() {
        return PayPlatform.ALIPAY;
    }
}
