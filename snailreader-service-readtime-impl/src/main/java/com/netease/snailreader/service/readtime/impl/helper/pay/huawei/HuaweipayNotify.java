package com.netease.snailreader.service.readtime.impl.helper.pay.huawei;

import java.util.Map;

import com.netease.snailreader.common.component.pay.huawei.AbstractHuaweipayNotify;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayPlatformSource;

/**
 * @author baizhichao
 */
public class HuaweipayNotify extends AbstractHuaweipayNotify implements PayPlatformSource {

    public HuaweipayNotify(Map<String, String> params) {
        super(params);
    }

    @Override
    protected String getPublicKey() {
        return HuaweipayConstants.PUBLIC_KEY;
    }

    @Override
    public PayPlatform getPayPlatform() {
        return PayPlatform.HUAWEI;
    }
}
