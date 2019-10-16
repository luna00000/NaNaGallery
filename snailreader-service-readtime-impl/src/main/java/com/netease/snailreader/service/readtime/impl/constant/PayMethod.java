package com.netease.snailreader.service.readtime.impl.constant;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.StringEnum;
import com.netease.snailreader.service.readtime.impl.helper.pay.alipay.AlipayConfig;
import com.netease.snailreader.service.readtime.impl.helper.pay.huawei.HuaweipayConfig;
import com.netease.snailreader.service.readtime.impl.helper.pay.meizu.MeizuPayConfig;
import com.netease.snailreader.service.readtime.impl.helper.pay.oppo.OppoPayConfig;
import com.netease.snailreader.service.readtime.impl.helper.pay.weixin.WeixinpayConfig;
import com.netease.snailreader.service.readtime.impl.helper.pay.xiaomi.XiaomipayConfig;

/**
 * @author baizhichao
 */
public enum PayMethod implements StringEnum {
    APP_BALANCE(PayPlatform.APP, "balance", null),

    APP_OUT(PayPlatform.APP, "out", null),

    APPLE_IAP(PayPlatform.APPLE, "iap", null),

    APPLE_IAP_SANDBOX(PayPlatform.APPLE, "iap.sandbox", null),

    WEIXINPAY_SDK(PayPlatform.WEIXINPAY, "sdk", WeixinpayConfig.APP),

    WEIXINPAY_JSAPI(PayPlatform.WEIXINPAY, "jsapi", WeixinpayConfig.JSAPI),

    WEIXINPAY_NATIVE(PayPlatform.WEIXINPAY, "native", WeixinpayConfig.NATIVE),

    WEIXINPAY_MWEB(PayPlatform.WEIXINPAY, "mweb", WeixinpayConfig.MWEB),

    WEIXINPAY_SDK_MALL(PayPlatform.WEIXINPAY, "sdk.mall", WeixinpayConfig.APP_MALL),

    WEIXINPAY_REMIT(PayPlatform.WEIXINPAY, "remit", WeixinpayConfig.REMIT),

    ALIPAY_SDK(PayPlatform.ALIPAY, "sdk", AlipayConfig.APP) {
        @Override
        public Object getRefundConfig() {
            return AlipayConfig.REFUND;
        }
    },

    ALIPAY_WAP(PayPlatform.ALIPAY, "wap", AlipayConfig.WAP),

    ALIPAY_SDK_MALL(PayPlatform.ALIPAY, "sdk.mall", AlipayConfig.APP_MALL) {
        @Override
        public Object getRefundConfig() {
            return AlipayConfig.REFUND_MALL;
        }
    },

    HUAWEI_IAP(PayPlatform.HUAWEI, "iap", HuaweipayConfig.IAP_GZ),

    HUAWEI_PRODUCT(PayPlatform.HUAWEI, "product", HuaweipayConfig.PRODUCT) {
        //华为海外支付，因为涉及不同币种，不做金额校验，以数据库商品配置价格为准
        @Override
        public boolean needCheckMoney() {
            return false;
        }
    },

    MEIZU_SDK(PayPlatform.MEIZU, "sdk", MeizuPayConfig.APP),

    OPPO_SDK(PayPlatform.OPPO, "sdk", OppoPayConfig.APP),

    XIAOMI_SDK(PayPlatform.XIAOMI, "sdk", XiaomipayConfig.SDK),

    ;

    private PayMethod(PayPlatform payPlatform, String type, Object payConfig) {
        this.payPlatform = payPlatform;
        this.type = type;
        this.payConfig = payConfig;
    }

    private PayPlatform payPlatform;

    private String type;

    private Object payConfig;

    public PayPlatform getPayPlatform() {
        return payPlatform;
    }

    public String getType() {
        return type;
    }

    public Object getPayConfig() {
        return payConfig;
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

    public boolean needCheckMoney() {
        return true;
    }

    public Object getRefundConfig() {
        throw new UnsupportedOperationException();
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
