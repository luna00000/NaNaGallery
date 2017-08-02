package com.netease.snailreader.service.readtime.impl.constant;

import org.apache.commons.lang3.StringUtils;

/**
 * 运行环境常量
 *
 * @author hzbaizhichao
 */
public enum AppEnvironment {
    DEV("dev", true),

    TEST("test", true),

    PRE("pre", false),

    ONLINE("online", false);

    private AppEnvironment(String stringValue, boolean devMode) {
        this.stringValue = stringValue;
        this.devMode = devMode;
    }

    private String stringValue;

    private boolean devMode;

    public String getStringValue() {
        return stringValue;
    }

    public boolean isDevMode() {
        return devMode;
    }

    public boolean is(String stringValue) {
        return StringUtils.equals(stringValue, getStringValue());
    }

    public static AppEnvironment parse(String stringValue) {
        for (AppEnvironment environment : values()) {
            if (environment.is(stringValue)) {
                return environment;
            }
        }
        return null;
    }
}
