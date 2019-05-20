package com.netease.snailreader.service.readtime.impl.helper.pay.oppo;

import com.netease.snailreader.common.component.pay.oppo.IOppoPayConfig;

/**
 * @author xuqiang
 * @since 2019-05-20
 */
public enum OppoPayConfig implements IOppoPayConfig {

    APP("com.netease.snailread", "3548511", "a0se2tn6uK8WS80gosGGoGGg8", "9b82C7352E1c3A2575C8d41f11c14f0c",
        "fc35c3b478824b247D66eB29cf730915"),
    ;

    private String packageName;

    private String appId;

    private String appKey;

    private String appSecret;

    private String appServerSecret;

    OppoPayConfig(String packageName, String appId, String appKey, String appSecret, String appServerSecret) {
        this.packageName = packageName;
        this.appId = appId;
        this.appKey = appKey;
        this.appSecret = appSecret;
        this.appServerSecret = appServerSecret;
    }

    @Override
    public String getPackageName() {
        return packageName;
    }

    @Override
    public String getAppId() {
        return appId;
    }

    @Override
    public String getAppKey() {
        return appKey;
    }

    @Override
    public String getAppSecret() {
        return appSecret;
    }

    @Override
    public String getAppServerSecret() {
        return appServerSecret;
    }
}
