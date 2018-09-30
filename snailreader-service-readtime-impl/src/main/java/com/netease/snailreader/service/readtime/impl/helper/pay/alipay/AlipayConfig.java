package com.netease.snailreader.service.readtime.impl.helper.pay.alipay;

import org.apache.commons.lang3.StringUtils;

import com.netease.snailreader.common.component.pay.alipay2.IAlipayConfig;

/**
 * @author baizhichao
 */
public enum AlipayConfig implements IAlipayConfig {

    WAP(PayType.WAP, AlipayConstants.APP_ID, AlipayConstants.PRIVATE_KEY),

    APP(PayType.APP, AlipayConstants.APP_ID, AlipayConstants.PRIVATE_KEY),

    APP_RENEW(PayType.APP_AUTO_RENEW, AlipayConstants.APP_ID, AlipayConstants.PRIVATE_KEY),
    ;

    private AlipayConfig(PayType payType, String appId, String privateKey) {
        this.payType = payType;
        this.appId = appId;
        this.privateKey = privateKey;
    }

    private PayType payType;

    private String appId;

    private String privateKey;

    @Override
    public PayType getPayType() {
        return payType;
    }

    @Override
    public String getAppId() {
        return appId;
    }

    @Override
    public String getPrivateKey() {
        return privateKey;
    }

    public static AlipayConfig parse(String method) {
        for (AlipayConfig config : values()) {
            if (StringUtils.equals(config.getPayType().getMethod(), method)) {
                return config;
            }
        }
        return null;
    }

}
