package com.netease.snailreader.service.readtime.impl.constant;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.StringEnum;

/**
 * @author baizhichao
 */
public enum PayMethod implements StringEnum {
    APPLE_IAP(PayPlatform.APPLE, "iap"),

    APPLE_IAP_SANDBOX(PayPlatform.APPLE, "iap.sandbox"),

    WEIXINPAY_SDK(PayPlatform.WEIXINPAY, "sdk"),

    WEIXINPAY_JSAPI(PayPlatform.WEIXINPAY, "jsapi"),

    WEIXINPAY_NATIVE(PayPlatform.WEIXINPAY, "native"),

    ALIPAY_SDK(PayPlatform.ALIPAY, "sdk"),

    ALIPAY_WAP(PayPlatform.ALIPAY, "wap"),

    HUAWEI_IAP(PayPlatform.HUAWEI, "iap");

    private PayMethod(PayPlatform payPlatform, String type) {
        this.payPlatform = payPlatform;
        this.type = type;
    }

    private PayPlatform payPlatform;

    private String type;

    public PayPlatform getPayPlatform() {
        return payPlatform;
    }

    public String getType() {
        return type;
    }

    @Override
    @JsonValue
    public String getStringValue() {
        return payPlatform.getStringValue() + "." + type;
    }

    @Override
    public boolean isNull() {
        return false;
    }

    public boolean is(String stringValue) {
        return StringUtils.equals(getStringValue(), stringValue);
    }

    public static PayMethod parse(String stringValue) {
        for (PayMethod payMethod : values()) {
            if (payMethod.is(stringValue)) {
                return payMethod;
            }
        }
        return null;
    }
}
