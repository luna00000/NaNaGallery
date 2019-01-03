package com.netease.snailreader.service.readtime.impl.helper.pay.alipay;

import java.util.Map;

import com.netease.snailreader.common.component.pay.alipay2.AbstractAlipayContractNotify;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayPlatformSource;

/**
 * @author xuqiang
 */
public class AlipayContractNotify extends AbstractAlipayContractNotify implements PayPlatformSource {

    public AlipayContractNotify(Map<String, String> params) {
        super(params);
    }

    @Override
    protected String getPublicKey() {
        return AlipayConstants.ALIPAY_PUBLIC_KEY_V1;
    }

    @Override
    public PayPlatform getPayPlatform() {
        return PayPlatform.ALIPAY;
    }
}
