package com.netease.snailreader.service.readtime.impl.helper.pay.meizu;

import com.netease.snailreader.common.component.pay.meizu.IMeizuPayConfig;

/**
 * @author xuqiang
 */
public enum MeizuPayConfig implements IMeizuPayConfig {

    APP(MeizuPayConstants.PACKAGE_NAME, MeizuPayConstants.APP_KEY);

    private String packageName;

    private String appKey;

    MeizuPayConfig(String packageName, String appKey) {
        this.packageName = packageName;
        this.appKey = appKey;
    }

    @Override
    public String getPackageName() {
        return packageName;
    }

    @Override
    public String getAppKey() {
        return appKey;
    }

}
