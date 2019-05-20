package com.netease.snailreader.service.readtime.impl.helper.pay.oppo;

import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;

/**
 * @author xuqiang
 * @since 2019-05-20
 */
public class OppoPayConstants {

    public static final String GOODS_NAME = "网易蜗牛读书商品";

    public static final String SUCCESS_MSG = "result=OK&resultMsg=成功";

    public static final String FAIL_MSG_PREFIX = "result=FAIL&resultMsg=";

    public static final String NOTIFY_URL =
            (CommonConfig.DEV_MODE ? "https://testp.du.163.com/" : "https://p.du.163.com/") + "pay/callback/oppo";

    public static final String PUBLIC_KEY = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCmreYIkPwVovKR8rLHWlFVw7YDfm9uQOJKL89Smt6ypXGVdrAKKl0wNYc3/jecAoPi2ylChfa2iRu5gunJyNmpWZzlCNRIau55fxGW0XEu553IiprOZcaw5OuYGlf60ga8QT6qToP0/dpiL/ZbmNUO9kUhosIjEu22uFgR+5cYyQIDAQAB";
}
