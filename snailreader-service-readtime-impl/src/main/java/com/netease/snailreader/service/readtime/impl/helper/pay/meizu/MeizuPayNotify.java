package com.netease.snailreader.service.readtime.impl.helper.pay.meizu;

import java.util.Map;

import com.netease.snailreader.common.component.pay.meizu.AbstractMeizuPayNotify;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayPlatformSource;

/**
 * @author xuqiang
 */
public class MeizuPayNotify extends AbstractMeizuPayNotify implements PayPlatformSource {

    public MeizuPayNotify(Map<String, String> params) {
        super(params);
    }

    @Override
    protected String getAppKey() {
        return MeizuPayConstants.APP_KEY;
    }

    @Override
    public PayPlatform getPayPlatform() {
        return PayPlatform.MEIZU;
    }

    @Override
    public boolean isSuccess() {
        return super.isSuccess();
    }
}
