package com.netease.snailreader.service.readtime.impl.helper.pay.huawei;

import java.util.Map;

import com.netease.snailreader.common.component.pay.huawei.AbstractHuaweipayNotify;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayPlatformSource;

/**
 * @author baizhichao
 */
public class HuaweipayNotify extends AbstractHuaweipayNotify implements PayPlatformSource {

    public static final String HUAWEI_EXT_PRODUCT_SIGN = "huaweiProduct";

    public static final String HUAWEI_EXT_GZ_SIGN = "huaweiGuangzhou";

    public HuaweipayNotify(Map<String, String> params) {
        super(params);
    }

    @Override
    protected String getPublicKey() {
        if (HUAWEI_EXT_PRODUCT_SIGN.equalsIgnoreCase(get("extReserved")) ||
            HUAWEI_EXT_GZ_SIGN.equalsIgnoreCase(get("extReserved"))) {
            return HuaweipayConstants.GZ_PUBLIC_KEY;
        } else {
            return HuaweipayConstants.PUBLIC_KEY;
        }
    }

    @Override
    public PayPlatform getPayPlatform() {
        return PayPlatform.HUAWEI;
    }
}
