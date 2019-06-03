package com.netease.snailreader.service.readtime.impl.helper.pay.alipay;

import java.util.HashMap;
import java.util.Map;

import com.netease.snailreader.common.component.pay.alipay2.AbstractAlipayNotify;
import com.netease.snailreader.common.component.pay.alipay2.AlipayCore;
import com.netease.snailreader.common.component.pay.alipay2.AlipaySignType;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.entity.trade.TradeType;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayPlatformSource;

/**
 * @author baizhichao
 */
public class AlipayNotify extends AbstractAlipayNotify implements PayPlatformSource {

    private final String[] publicKeys = new String[]{ AlipayConstants.ALIPAY_PUBLIC_KEY,
                                                      AlipayConstants.ALIPAY_PUBLIC_KEY_V1,
                                                      AlipayConstants.ALIPAY_PUBLIC_KEY_MALL };

    public AlipayNotify(Map<String, String> params) {
        super(params);
    }

    @Override
    public boolean validateSign() {
        Map<String, String> map = new HashMap<>(getParams());
        //兼容wap支付时前端在回调url中传了参数的情况，这部分支付宝不会加入签名
        if ("alipay.trade.wap.pay.return".equals(get("method"))) {
            map.remove("tradeNo");
        }
        String sign = map.remove("sign");
        AlipaySignType signType = AlipaySignType.valueOf(map.remove("sign_type"));
        for (String publicKey : publicKeys) {
            try {
                if (AlipayCore.validateSign(map, sign, publicKey, signType)) {
                    return true;
                }
            } catch (Exception ignore) {
            }
        }
        return false;
    }

    @Override
    protected String getPublicKey() {
        throw new IllegalStateException();
    }

    @Override
    public PayPlatform getPayPlatform() {
        return PayPlatform.ALIPAY;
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
