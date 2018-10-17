package com.netease.snailreader.service.readtime.impl.helper.pay.weixin;

import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;

/**
 * @author baizhichao
 */
public class WeixinpayConstants {

    public static final String BODY = "网易蜗牛读书产品";

    public static final String PLAN_ID = CommonConfig.DEV_MODE ? "122506" : "122511";

    public static final String PAY_NOTIFY_URL =
            CommonConfig.DEV_MODE ? "https://testp.du.163.com/pay/callback/weixinpay"
                                  : "https://p.du.163.com/pay/callback/weixinpay";

    public static final String CONTRACT_NOTIFY_URL =
            CommonConfig.DEV_MODE ? "https://testp.du.163.com/pay/callback/weixin/contract"
                                  : "https://p.du.163.com/pay/callback/weixin/contract";

    public static final String SUCCESS_MSG = "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
}
