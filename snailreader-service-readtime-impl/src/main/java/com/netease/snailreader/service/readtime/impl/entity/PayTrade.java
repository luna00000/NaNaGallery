package com.netease.snailreader.service.readtime.impl.entity;

import com.netease.snailreader.service.readtime.impl.constant.PayMethod;

/**
 * @author baizhichao
 */
public interface PayTrade {

    String getPlatformTradeNo();

    long getTradeTime();

    int getTradeMoneyInCents();

    PayMethod getPayMethod();

    String getUserIp();
}
