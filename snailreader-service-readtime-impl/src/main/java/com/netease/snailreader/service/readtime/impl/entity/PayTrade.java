package com.netease.snailreader.service.readtime.impl.entity;

import com.netease.snailreader.service.readtime.impl.constant.PayMethod;

/**
 * @author baizhichao
 */
public interface PayTrade {

    long getUserId();

    String getPlatformTradeNo();

    long getTradeTime();

    int getTradeMoneyInCents();

    PayMethod getPayMethod();

    String getUserIp();

    boolean isWithhold();
}
