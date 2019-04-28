package com.netease.snailreader.service.readtime.impl.helper.pay.alipay;

import org.apache.commons.lang3.StringUtils;

import com.netease.snailreader.common.component.pay.alipay2.AlipaySignType;
import com.netease.snailreader.common.component.pay.alipay2.IAlipayConfig;

/**
 * @author baizhichao
 */
public enum AlipayConfig implements IAlipayConfig {

    WAP(PayType.WAP, AlipayConstants.APP_ID, AlipayConstants.PARTNER_ID, AlipayConstants.PRIVATE_KEY),

    APP(PayType.APP, AlipayConstants.APP_ID, AlipayConstants.PARTNER_ID, AlipayConstants.PRIVATE_KEY),

    REFUND(PayType.REFUND, AlipayConstants.APP_ID, AlipayConstants.PARTNER_ID, AlipayConstants.PRIVATE_KEY),

    APP_CONTRACT(PayType.APP_CONTRACT, AlipayConstants.APP_ID, AlipayConstants.PARTNER_ID, AlipayConstants.PRIVATE_KEY),

    APP_WITHHOLD(PayType.APP_WITHHOLD, AlipayConstants.APP_ID, AlipayConstants.PARTNER_ID, AlipayConstants.PRIVATE_KEY),

    APP_MALL(PayType.APP, AlipayConstants.APP_ID_MALL, null, AlipayConstants.PRIVATE_KEY_MALL) {
        @Override
        public AlipaySignType getSignType() {
            return AlipaySignType.RSA2;
        }
    },

    REFUND_MALL(PayType.REFUND, AlipayConstants.APP_ID_MALL, null, AlipayConstants.PRIVATE_KEY_MALL) {
        @Override
        public AlipaySignType getSignType() {
            return AlipaySignType.RSA2;
        }
    };

    private AlipayConfig(PayType payType, String appId, String partnerId, String privateKey) {
        this.payType = payType;
        this.appId = appId;
        this.partnerId = partnerId;
        this.privateKey = privateKey;
    }

    private PayType payType;

    private String appId;

    private String partnerId;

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
    public String getPartnerId() {
        return partnerId;
    }

    @Override
    public String getPrivateKey() {
        return privateKey;
    }

    public AlipaySignType getSignType() {
        return AlipaySignType.RSA;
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
