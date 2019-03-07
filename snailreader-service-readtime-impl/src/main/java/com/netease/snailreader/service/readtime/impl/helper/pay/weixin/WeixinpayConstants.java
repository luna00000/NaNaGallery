package com.netease.snailreader.service.readtime.impl.helper.pay.weixin;

import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;

/**
 * @author baizhichao
 */
public class WeixinpayConstants {

    public static final String BODY = "网易蜗牛读书产品";

    public static String PAY_NOTIFY_URL;

    public static String CONTRACT_NOTIFY_URL;

    public static String REFUND_NOTIFY_URL;

    static {
        String payCallbackSuffix = "/pay/callback/weixinpay";
        String contractCallbackSuffix = "/pay/callback/weixin/contract";
        String refundSuffix = "/pay/callback/weixin/refund";
        String host;
        if (CommonConfig.ENV.ONLINE_ENV) {
            host = "https://p.du.163.com";
        } else if (CommonConfig.ENV.PRE_ENV) {
            host = "https://prep.du.163.com";
        } else {
            host = "https://testp.du.163.com";
        }
        PAY_NOTIFY_URL = host + payCallbackSuffix;
        CONTRACT_NOTIFY_URL = host + contractCallbackSuffix;
        REFUND_NOTIFY_URL = host + refundSuffix;
    }

    public static final String SUCCESS_MSG = "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
}
