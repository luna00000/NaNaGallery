package com.netease.snailreader.service.readtime.impl.helper.pay.weixin;

import org.apache.commons.lang3.StringUtils;

import com.netease.snailreader.common.component.pay.weixin.IWeixinpayConfig;

/**
 * @author baizhichao
 */
public enum WeixinpayConfig implements IWeixinpayConfig {
    APP("wx0ca9ea7300df70cd", "1387797602", "f8ec990949da460ab6290ccb92c95e9a", PayType.APP),

    PAP("wx0ca9ea7300df70cd", "1387797602", "f8ec990949da460ab6290ccb92c95e9a", PayType.PAP),

    JSAPI("wx50510770e961b73f", "1387797602", "f8ec990949da460ab6290ccb92c95e9a", PayType.JSAPI),

    NATIVE("wx50510770e961b73f", "1387797602", "f8ec990949da460ab6290ccb92c95e9a", PayType.NATIVE),

    MWEB("wx0ca9ea7300df70cd", "1387797602", "f8ec990949da460ab6290ccb92c95e9a", PayType.MWEB);

    private WeixinpayConfig(String appId, String mchId, String apiKey, PayType payType) {
        this.appId = appId;
        this.mchId = mchId;
        this.apiKey = apiKey;
        this.payType = payType;
    }

    private String appId;

    private String mchId;

    private String apiKey;

    private PayType payType;

    @Override
    public String getAppId() {
        return appId;
    }

    @Override
    public String getMchId() {
        return mchId;
    }

    @Override
    public String getApiKey() {
        return apiKey;
    }

    @Override
    public PayType getPayType() {
        return payType;
    }

    public static WeixinpayConfig parse(String tradeType) {
        for (WeixinpayConfig config : values()) {
            if (StringUtils.equals(config.getPayType().getTradeType(), tradeType)) {
                return config;
            }
        }
        return null;
    }
}
