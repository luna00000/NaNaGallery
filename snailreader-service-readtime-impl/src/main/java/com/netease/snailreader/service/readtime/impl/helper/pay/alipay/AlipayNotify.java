package com.netease.snailreader.service.readtime.impl.helper.pay.alipay;

import java.util.HashMap;
import java.util.Map;

import com.netease.snailreader.common.component.pay.alipay2.AbstractAlipayNotify;
import com.netease.snailreader.common.component.pay.alipay2.AlipayCore;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.entity.trade.TradeType;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayPlatformSource;

/**
 * @author baizhichao
 */
public class AlipayNotify extends AbstractAlipayNotify implements PayPlatformSource {

    public AlipayNotify(Map<String, String> params) {
        super(params);
    }

    @Override
    public boolean validateSign() {
        Map<String, String> map = new HashMap<>(getParams());
        String sign = map.remove("sign");
        String signType = map.remove("sign_type");
        boolean valid = AlipayCore.validateSign(map, sign, getPublicKey());
        if (!valid) {
            return "RSA".equals(signType) && AlipayCore.validateSign(map, sign, getPublicKeyV1());
        } else {
            return true;
        }
    }

    @Override
    protected String getPublicKey() {
        return AlipayConstants.ALIPAY_PUBLIC_KEY;
    }

    @Override
    public PayPlatform getPayPlatform() {
        return PayPlatform.ALIPAY;
    }

    private String getPublicKeyV1() {
        return AlipayConstants.ALIPAY_PUBLIC_KEY_V1;
    }

    public String getNotifyType() {
        return get("notify_type");
    }

    public String getOutBizNo() {
        return get("out_biz_no");
    }

    public boolean isRefundSync() {
        String outBizNo = getOutBizNo();
        return "trade_status_sync".equalsIgnoreCase(getNotifyType()) && outBizNo != null &&
               outBizNo.startsWith(TradeType.REFUND_TRADE.getPrefix());
    }
}
