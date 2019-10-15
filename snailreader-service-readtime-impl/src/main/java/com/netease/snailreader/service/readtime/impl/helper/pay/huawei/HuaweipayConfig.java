package com.netease.snailreader.service.readtime.impl.helper.pay.huawei;

import com.netease.snailreader.common.component.pay.huawei.IHuaweipayConfig;

/**
 * @author baizhichao
 */
public enum HuaweipayConfig implements IHuaweipayConfig {

    /**
     * 华为国内IAP - 杭州商户
     */
    @Deprecated IAP("10824450", "890086000102063027", "网易蜗牛读书", HuaweipayConstants.PRIVATE_KEY),

    /**
     * 华为国内IAP - 广州商户
     * 201910 从IAP切换到IAP_GZ，此配置和华为海外的相同
     */
    IAP_GZ("10824450", "890086000102062631", "网易蜗牛读书", HuaweipayConstants.GZ_PRIVATE_KEY),

    /**
     * 华为海外IAP - 广州商户
     */
    PRODUCT("100406103", "890086000102062631", "网易蜗牛读书", HuaweipayConstants.GZ_PRIVATE_KEY);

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
