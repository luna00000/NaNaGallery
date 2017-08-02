package com.netease.snailreader.service.readtime.impl.helper.pay.huawei;

import com.netease.snailreader.common.component.pay.huawei.IHuaweipayConfig;

/**
 * @author baizhichao
 */
public enum HuaweipayConfig implements IHuaweipayConfig {
    IAP("10824450", "890086000102063027", "网易蜗牛读书", HuaweipayConstants.PRIVATE_KEY);

    private HuaweipayConfig(String applicationId, String merchantId, String merchantName, String privateKey) {
        this.applicationId = applicationId;
        this.merchantId = merchantId;
        this.merchantName = merchantName;
        this.privateKey = privateKey;
    }

    private String applicationId;

    private String merchantId;

    private String merchantName;

    private String privateKey;

    @Override
    public String getApplicationId() {
        return applicationId;
    }

    @Override
    public String getMerchantId() {
        return merchantId;
    }

    @Override
    public String getMerchantName() {
        return merchantName;
    }

    @Override
    public String getPrivateKey() {
        return privateKey;
    }
}
