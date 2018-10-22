package com.netease.snailreader.service.readtime.impl.helper.pay.alipay;

import java.util.HashMap;
import java.util.Map;

import com.netease.snailreader.common.component.pay.alipay2.AbstractAlipayNotify;
import com.netease.snailreader.common.component.pay.alipay2.AlipayCore;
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
    public boolean validateSign() {
        Map<String, String> map = new HashMap<String, String>(getParams());
        String sign = map.remove("sign");
        boolean valid = AlipayCore.validateSign(map, sign, getPublicKey());
        if (!valid) {
            String signType = map.remove("sign_type");
            System.out.println("1");
            return "RSA".equals(signType) && AlipayCore.validateSign(map, sign, getPublicKeyV1());
        } else {
            return true;
        }
    }

    @Override
    protected String getPublicKey() {
        return AlipayConstants.ALIPAY_PUBLIC_KEY;
    }

    public String getPublicKeyV1() {
        return AlipayConstants.ALIPAY_PUBLIC_KEY2;
    }

    @Override
    public PayPlatform getPayPlatform() {
        return PayPlatform.ALIPAY;
    }
}
