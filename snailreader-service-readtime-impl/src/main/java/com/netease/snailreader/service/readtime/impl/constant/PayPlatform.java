package com.netease.snailreader.service.readtime.impl.constant;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.StringEnum;

/**
 * @author baizhichao
 */
public enum PayPlatform implements StringEnum {
    APP("app"),

    ALIPAY("alipay"),

    WEIXINPAY("weixinpay"),

    APPLE("apple"),

    HUAWEI("huawei"),

    MEIZU("meizu");

    private PayPlatform(String stringValue) {
        this.stringValue = stringValue;
    }

    private String stringValue;

    @Override
    @JsonValue
    public String getStringValue() {
        return stringValue;
    }

    @Override
    public boolean isNull() {
        return false;
    }

    public boolean is(String stringValue) {
        return StringUtils.equals(stringValue, getStringValue());
    }
}
