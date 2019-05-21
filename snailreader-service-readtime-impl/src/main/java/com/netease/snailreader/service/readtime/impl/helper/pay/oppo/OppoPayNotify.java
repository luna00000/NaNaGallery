package com.netease.snailreader.service.readtime.impl.helper.pay.oppo;

import java.util.Map;

import com.netease.snailreader.common.component.pay.oppo.AbstractOppoPayNotify;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayPlatformSource;

/**
 * @author xuqiang
 * @since 2019-05-20
 */
public class OppoPayNotify extends AbstractOppoPayNotify implements PayPlatformSource {
    public OppoPayNotify(Map<String, String> params) {
        super(params);
    }

    @Override
    public PayPlatform getPayPlatform() {
        return PayPlatform.OPPO;
    }

    @Override
    public String getPublicKey() {
        return OppoPayConstants.PUBLIC_KEY;
    }
}
