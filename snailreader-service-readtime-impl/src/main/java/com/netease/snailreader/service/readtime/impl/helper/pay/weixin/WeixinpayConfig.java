package com.netease.snailreader.service.readtime.impl.helper.pay.weixin;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.netease.snailreader.common.component.pay.weixin.IWeixinpayConfig;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;

/**
 * @author baizhichao
 */
public enum WeixinpayConfig implements IWeixinpayConfig {
    APP("wx0ca9ea7300df70cd", "1387797602", "f8ec990949da460ab6290ccb92c95e9a", PayType.APP),

    PAP("wx0ca9ea7300df70cd", "1387797602", "f8ec990949da460ab6290ccb92c95e9a", PayType.PAP),

    JSAPI("wx50510770e961b73f", "1387797602", "f8ec990949da460ab6290ccb92c95e9a", PayType.JSAPI),

    NATIVE("wx50510770e961b73f", "1387797602", "f8ec990949da460ab6290ccb92c95e9a", PayType.NATIVE),

    MWEB("wx0ca9ea7300df70cd", "1387797602", "f8ec990949da460ab6290ccb92c95e9a", PayType.MWEB),

    APP_MALL("wx0ca9ea7300df70cd", "1292213201", "abcdefghijklmnopqrstuvwxyz123456", PayType.APP),

    REMIT("wx0ca9ea7300df70cd", "1292213201", "abcdefghijklmnopqrstuvwxyz123456", PayType.APP);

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

    public static String getPlanId(int days) {
        String planId;
        if (CommonConfig.DEV_MODE) {
            // 测试环境自动续费模板
            planId = "122506";
        } else {
            if (days == 7) {
                // 7天自动续费模板
                planId = "122511";
            } else if (days == 30) {
                // 30天自动续费模板
                planId = "122512";
            } else if (days == 180) {
                // 180天自动续费模板
                planId = "122509";
            } else if (days == 365) {
                // 365天自动续费模板
                planId = "122510";
            } else {
                // 等微信配置好了重新配置这个
                planId = "122511";
            }
        }
        return planId;
    }

    private static Map<String, String> mchKeyMap;

    public static String getApiKey(String mchId) {
        if (mchKeyMap == null) {
            synchronized (WeixinpayConfig.class) {
                if (mchKeyMap == null) {
                    mchKeyMap = new HashMap<>();
                    for (WeixinpayConfig config : values()) {
                        mchKeyMap.put(config.getMchId(), config.getApiKey());
                    }
                }
            }
        }
        return mchKeyMap.get(mchId);
    }
}
