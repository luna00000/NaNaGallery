package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author baizhichao
 */
public enum UserBalanceGainWay implements IntEnum {

    //充值
    RECHARGE(1),;

    private UserBalanceGainWay(int intValue) {
        this.intValue = intValue;
    }

    private int intValue;

    @Override
    public int getIntValue() {
        return intValue;
    }

    @Override
    public boolean isNull() {
        return false;
    }

    public boolean is(int intValue) {
        return getIntValue() == intValue;
    }
}
