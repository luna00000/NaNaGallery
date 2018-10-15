package com.netease.snailreader.service.readtime.impl.helper.pay.alipay;

import java.util.HashMap;
import java.util.Map;

import com.netease.snailreader.common.component.pay.alipay2.AbstractAlipayContractNotify;
import com.netease.snailreader.common.component.pay.alipay2.AlipayCore;
import com.netease.snailreader.common.component.uri.UriParams;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayPlatformSource;

/**
 * @author xuqiang
 */
public class AlipayContractNotify extends AbstractAlipayContractNotify implements PayPlatformSource {

    public AlipayContractNotify(Map<String, String> params) {
        super(params);
    }

    public static void main(String[] args) {
        UriParams uriParams = new UriParams();
        uriParams.add("partner", "2088521154473884");
        uriParams.add("notify_time", "2018-10-15 19:21:58");
        uriParams.add("sign_modify_time", "2018-10-15 19:21:58");
        uriParams.add("status", "NORMAL");
        uriParams.add("agreement_no", "20185815470830545446");
        uriParams.add("sign_type", "RSA");
        uriParams.add("alipay_user_id", "2088612085236465");
        uriParams.add("notify_type", "dut_user_sign");
        uriParams.add("invalid_time", "2115-02-01 00:00:00");
        uriParams.add("sign",
                      "W8KNh+N7xOVa09cG1aFV2aFA/6Mk9U+U8QKa5QkGTC7z721JutSD4IU108gNdYrKOs8oKC2UlZTEkyXzEFEKeaTn/zMIQBLSoS28EglWF+TZ2Ll15q3Ua46o3f8Yp+4KJ/gFpdmBEHtZt66YheRG87a2OkOOQxAHXY30iTZeq/Q=");
        uriParams.add("valid_time", "2018-10-15 19:21:58");
        uriParams.add("product_code", "GENERAL_WITHHOLDING_P");
        uriParams.add("external_sign_no", "28");
        uriParams.add("scene", "INDUSTRY|MOBILE");
        uriParams.add("notify_id", "2018101500222192158051570547740528");
        uriParams.add("external_user_id", "50003749");
        uriParams.add("sign_time", "2018-10-15 19:21:58");
        // AlipayContractNotify notify = new AlipayContractNotify(uriParams.asSingleValueMap());
        Map<String, String> map = new HashMap<>(uriParams.asSingleValueMap());
        String sign = map.remove("sign");
        map.remove("sign_type");
        System.out.println(map);
        System.out.println(AlipayCore.validateSign(map, sign, AlipayConstants.ALIPAY_PUBLIC_KEY2));
    }

    @Override
    protected String getPublicKey() {
        return AlipayConstants.ALIPAY_PUBLIC_KEY;
    }

    @Override
    public PayPlatform getPayPlatform() {
        return PayPlatform.ALIPAY;
    }
}
