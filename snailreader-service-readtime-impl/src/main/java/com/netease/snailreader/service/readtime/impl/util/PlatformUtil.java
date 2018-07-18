package com.netease.snailreader.service.readtime.impl.util;

import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;

/**
 * @author baizhichao
 */
public class PlatformUtil {

    /**
     * iphone、ipad共用
     * android、androidInk共用
     */
    public static String toTradePlatform(String platform) {
        ClientPlatform clientPlatform = ClientPlatform.parse(platform);
        if (clientPlatform == null) {
            throw new IllegalArgumentException("unexpected platform:" + platform);
        }
        return clientPlatform.getTradePlatform().getStringValue();
    }
}
