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

    /**
     * 纸书购买使用的appId
     */
    public static final String APP_ID_MALL = "2015120200901653";

    /**
     * 纸书购买使用的私钥
     */
    public static final String PRIVATE_KEY_MALL = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQC5sPQV3WTZ8nrRKpBSHOyfziMqPqNAXj051mfb37s6QXV+Y/VM4VHy+2+uUQ28yg1EUCVOy2npmG7WWXUQDc4nfY1HOHdrv+Iu7/YcPaDzRgXJqzvqhIcB+rgC5wRqsmDK/BHjiWKBpa7GjAsFRb/vSM+2grlmVhfiPgKGwzh4BB3/dNF1sF+eoXMAjG1Emjldon1QwCyDXbsXEX3lxllw2MB51hFYzztyK5e6F+TNCYYBvCXMBgt2h2Oth3F9MTUMvmEMtWivfO/xoybM/yOWeOkWE3uTL0XnvoocBio14TYThznl9/fdKjtM86K1knGKZpmACuXG5abew1YAJ0ZPAgMBAAECggEBAJt8DCXyx+unGifimA3pokj9dnx9Dn1ra6DuYvC9GizhetxmHpRNZy0qVI2F2RbnqMw2v8aGlRzAQq7BIUBcDu8KNi4YngZfGalrzIxBHnAVhesjsnvglJuXsFTd09jznBDbmK8J7q3Yacxenyu/B8P5F9QfCdci58TNX5gwByyV9JXjh0/0DBZm88e9XfCtvyb+T9dfpAWYWcrrGrAK71L8B5T3Lr6xBCw/4VUPqmt1cG7Caw3B2JJ5eh1U5JY72cU+kygWNIpvpSvcFa5i+FhOMSnUsYYru0ORbGdZ5Vmfi0X0JVzHOmrM+qd/BoFHjzT9++/qtW2MhgYPbS298WECgYEA/fLwPBkCrhFdpJVSRKHoChLP0qGdMp8jdsvSaQ8HyCPDCDMehIghaaMQibBJwJMVzm49Cc3VGin5Ux2YZ0Ynx1fdedNdUz8oC0UMgOBj8yD78IY0tVHVyLFUnVrgEdQ8XMTyU1KfkCZbcbrUeYYVhXjOFGPPNQvhsRlzX+Ay1VMCgYEAuzDi3juUBFE4fO+F5JJxxTSN7YRs/Er85WQsHXa/nZITJsJKe3PO2n+v+ZUP4k3FFevlP0KO4tX6Z0NppcCUWqY6hstHkQXMo09DP4+s1EMTMqHxfmGbdw7VCOjA+NkL9hL3ADXflXDfOGRNj0Fyuzt2vZYEK3n5surstgpBz5UCgYBR+TCpBZ3C2KI0tWq38td3IPlq0XZv18TX3RVPimWFql2TcQTh3RuEAPoeqAQ2oIQCfb1AQ+wNJQ1xUfVXKONAStGYOK1AaPuhH6nYlBZPbg9FZdzvxrnOrcdVf/ciajMN8xkR4nLVUjxkat2ZWLnrusIy/MDvK6WvyDpg8XsXNwKBgQCEIL6SJLWW0omvzhXRP/kkPLNNiuKutnOJq0pkRbR9EWWJPyz5tMW2ftiEr821bDWIAqkfHOjkfiswhmnlAGj3D0xSZtwOJmzKfSE3lT9l2C6N17cxAM6OnB6NGlVTkUibGcnVETHPNwuor0v7qTPFqvRmX6Rz17YDr0UEPXs0fQKBgGMynhfGetXtiFkVea8Ixc9wf7SPOEku4rQBJqwxqw24L1FaUESinN407hHCO9bDh2+xWkPB23TxXpvlJA9AT80OQyQne80sDJEiOkd0W7LG2q2yzi9htJgu9JG0kT3e2t8UGYwYeytRJrb1+lhf6uIXUjrpMK39Sk5s675heVmS";

    /**
     * 纸书购买回调的支付宝公钥
     */
    public static final String ALIPAY_PUBLIC_KEY_MALL = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAgn89iOhVDjKlDhh0fYA/1DxjKMcXMqG6IxT1JLxtZHT+eaq0s2/P3DdF/ZhF1dKwW4UbIz8t55c3bWxPEd1bCKBRmao2vifSpK0B2AtWmR6MeHQpkZBFPGV+DM6LcUGXX11GD4mod22IipyRNykoqb1oXAx8XXSOZO3/Wd7FSXsYzdhqm7gDkjPc7l5PaV4GdjBJYZXJUC8PbgJsI0hiRwEXBW7Q297Jr3IQGNcXJvj4e++CutXexS8jMkaJZBw8ZTobK/Htmbp1R/gJcqz8GPBAQuLBUnMTRcLr1/VfIMlQe54yOgHxumKhgfsAb9xc3hg6HdzdF3yUjRJrCoOOFQIDAQAB";

    public static final String SUCCESS_MSG = "success";

    public static final String PAY_NOTIFY_URL = CommonConfig.DEV_MODE ? "https://testp.du.163.com/pay/callback/alipay"
                                                                      : "https://p.du.163.com/pay/callback/alipay";

    public static final String CONTRACT_REQUEST_FROM_URL = "nesnailreader://purchase?autoRenewResult=0";

    public static final String CONTRACT_RETURN_URL = "nesnailreader://purchase?autoRenewResult=1";

    public static final String CONTRACT_NOTIFY_URL =
            CommonConfig.DEV_MODE ? "https://testp.du.163.com/pay/callback/alipay/contract"
                                  : "https://p.du.163.com/pay/callback/alipay/contract";
}
