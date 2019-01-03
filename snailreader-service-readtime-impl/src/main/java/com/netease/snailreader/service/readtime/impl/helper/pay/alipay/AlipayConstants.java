package com.netease.snailreader.service.readtime.impl.helper.pay.alipay;

import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;

/**
 * @author baizhichao
 */
public class AlipayConstants {

    public static final String GOODS_NAME = "网易蜗牛读书产品";

    public static final String APP_ID = "2016102902398343";

    public static final String PARTNER_ID = "2088521154473884";

    /**
     * 商户的私钥信息
     */
    public static final String PRIVATE_KEY = CommonConfig.Key.PRIVATE_KEY;

    /**
     * 支付宝的公钥信息 2.0 相关使用
     */
    public static final String ALIPAY_PUBLIC_KEY = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDDI6d306Q8fIfCOaTXyiUeJHkrIvYISRcc73s3vF1ZT7XN8RNPwJxo8pWaJMmvyTn9N4HQ632qJBVHf8sxHi/fEsraprwCtzvzQETrNRwVxLO5jVmRGi60j8Ue1efIlzPXV9je9mkjzOmdssymZkh2QhUrCmZYI/FCEa3/cNMW0QIDAQAB";

    /**
     * 支付宝的公钥信息 1.0 相关使用 (签约/订单)
     */
    public static final String ALIPAY_PUBLIC_KEY_V1 = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCnxj/9qwVfgoUh/y2W89L6BkRAFljhNhgPdyPuBV64bfQNN1PjbCzkIM6qRdKBoLPXmKKMiFYnkd6rAoprih3/PrQEB/VsW8OoM8fxn67UDYuyBTqA23MML9q1+ilIZwBC2AQ2UBVOrFXfFl75p6/B5KsiNG9zpgmLCUYuLkxpLQIDAQAB";

    public static final String SUCCESS_MSG = "success";

    public static final String PAY_NOTIFY_URL = CommonConfig.DEV_MODE ? "https://testp.du.163.com/pay/callback/alipay"
                                                                      : "https://p.du.163.com/pay/callback/alipay";

    public static final String CONTRACT_REQUEST_FROM_URL = "nesnailreader://purchase?autoRenewResult=0";

    public static final String CONTRACT_RETURN_URL = "nesnailreader://purchase?autoRenewResult=1";

    public static final String CONTRACT_NOTIFY_URL =
            CommonConfig.DEV_MODE ? "https://testp.du.163.com/pay/callback/alipay/contract"
                                  : "https://p.du.163.com/pay/callback/alipay/contract";
}
