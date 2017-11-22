package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author baizhichao
 */
public enum UserBalanceGainWay implements IntEnum {

    TRANSFER_IN(-2, "账号余额迁移"),

    TRANSFER_OUT(-1, "账号余额迁移"),

    RECHARGE(1, "充值"),

    BUY_COIN(2, "购买蜗牛壳"),

    BUY_READ_TIME(3, "购买时长"),

    UNLOCK_READ_TIME(4, "解锁当天时长"),

    AUTO_UNLOCK_READ_TIME(5, "自动解锁当天时长");

    private UserBalanceGainWay(int intValue, String description) {
        this.intValue = intValue;
        this.description = description;
    }

    private int intValue;

    private String description;

    @Override
    public int getIntValue() {
        return intValue;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public boolean isNull() {
        return false;
    }

    public boolean is(int intValue) {
        return getIntValue() == intValue;
    }
}
