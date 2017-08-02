package com.netease.snailreader.service.readtime.impl.constant;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.StringEnum;

public enum ClientPlatform implements StringEnum {
    ANDROID("android", "Android", "official"),

    IPHONE("iphone", "iPhone", "appstore"),

    //客户端通用平台标识
    CLIENT("_client", "", ""),

    UNKNOWN("_unknown", "", "");

    private ClientPlatform(String stringValue, String displayValue, String defaultChannelId) {
        this.stringValue = stringValue;
        this.displayValue = displayValue;
        this.defaultChannelId = defaultChannelId;
    }

    private String stringValue;

    private String displayValue;

    private String defaultChannelId;

    @Override
    @JsonValue
    public String getStringValue() {
        return stringValue;
    }

    public String getDisplayValue() {
        return displayValue;
    }

    public String getDefaultChannelId() {
        return defaultChannelId;
    }

    @Override
    public boolean isNull() {
        return false;
    }

    public boolean is(String stringValue) {
        return StringUtils.equalsIgnoreCase(getStringValue(), stringValue);
    }

    @JsonCreator
    public static ClientPlatform parse(String stringValue) {
        return parse(stringValue, null);
    }

    public static ClientPlatform parse(String stringValue, ClientPlatform defaultValue) {
        for (ClientPlatform clientPlatform : values()) {
            if (clientPlatform.is(stringValue)) {
                return clientPlatform;
            }
        }
        return defaultValue;
    }

}
