package com.netease.snailreader.service.readtime.impl.helper.pay.xiaomi;

import com.netease.snailreader.common.component.pay.xiaomi.IXiaomipayConfig;

/**
 * @author baizhichao
 */
public enum XiaomipayConfig implements IXiaomipayConfig {
    SDK("2882303761517550269", "+1Zg3eYvLZU3JGX8d9Rcmg=="),

    ;

    private XiaomipayConfig(String appId, String appSecret) {
        this.appId = appId;
        this.appSecret = appSecret;
    }

    private String appId;

    private String appSecret;

    @Override
    public String getAppId() {
        return appId;
    }

    @Override
    public String getAppSecret() {
        return appSecret;
    }
}
