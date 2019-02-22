package com.netease.snailreader.service.readtime.impl.util;

import java.security.SecureRandom;
import java.util.Random;

import org.apache.commons.lang3.RandomStringUtils;

import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.entity.trade.TradeType;

/**
 * @author xuqiang
 */
public class TradeUtil {

    private static final Random random = new SecureRandom();

    public static String genTradeNo(long userId, long time, TradeType tradeType) {
        StringBuilder builder = new StringBuilder();
        builder.append(tradeType.getPrefix());
        builder.append(DateUtil.formatTime(time, "yyyyMMddHHmmssSSS"));
        builder.append(RandomStringUtils.random(3, 0, 0, false, true, null, random));
        builder.append(String.format("%03d", userId % 1000));
        return builder.toString();
    }
}
