package com.netease.snailreader.service.readtime.impl.constant;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.StringEnum;

/**
 * @author baizhichao
 */
public enum PayPlatform implements StringEnum {
    APP("app", "余额购买"),

    ALIPAY("alipay", "支付宝"),

    WEIXINPAY("weixinpay", "微信支付"),

    APPLE("apple", "苹果App Store支付"),

    HUAWEI("huawei", "华为支付"),

    MEIZU("meizu", "魅族支付"),

    OPPO("oppo", "oppo支付"),

    XIAOMI("xiaomi", "小米支付"),

    ;

    private PayPlatform(String stringValue, String showName) {
        this.stringValue = stringValue;
        this.showName = showName;
    }

    private String stringValue;

    private String showName;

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

    public String getShowName() {
        return showName;
    }
}
