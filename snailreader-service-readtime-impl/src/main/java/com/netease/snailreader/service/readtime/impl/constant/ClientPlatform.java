package com.netease.snailreader.service.readtime.impl.constant;

import java.util.Set;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.StringEnum;
import com.netease.snailreader.common.util.CollectionUtil;

public enum ClientPlatform implements StringEnum {
    ANDROID("android", "Android", "official") {
        @Override
        public ClientPlatform getTradePlatform() {
            return this;
        }
    },

    ANDROID_INK("androidink", "Android-Ink", "official") {
        @Override
        public ClientPlatform getTradePlatform() {
            return ANDROID;
        }
    },

    IPHONE("iphone", "iPhone", "appstore") {
        @Override
        public ClientPlatform getTradePlatform() {
            return this;
        }
    },

    IPAD("ipad", "iPad", "appstore") {
        @Override
        public ClientPlatform getTradePlatform() {
            return IPHONE;
        }
    },

    //客户端通用平台标识
    CLIENT("_client", "", ""),

    WEB("web", "web", null),

    UNKNOWN("_unknown", "", "");

    private ClientPlatform(String stringValue, String displayValue, String defaultChannelId) {
        this.stringValue = stringValue;
        this.displayValue = displayValue;
        this.defaultChannelId = defaultChannelId;
    }

    private final String stringValue;

    private final String displayValue;

    private final String defaultChannelId;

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

    public ClientPlatform getTradePlatform() {
        throw new UnsupportedOperationException();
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

    private static Set<ClientPlatform> APP_CLIENT = CollectionUtil
            .createSet(ANDROID, ANDROID_INK, IPHONE, IPAD, CLIENT);

    private static Set<ClientPlatform> WEB_CLIENT = CollectionUtil.createSet(WEB);

    public static Set<ClientPlatform> getAppClient() {
        return APP_CLIENT;
    }

    public static Set<ClientPlatform> getWebClient() {
        return WEB_CLIENT;
    }
}
