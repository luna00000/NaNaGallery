package com.netease.snailreader.service.readtime.impl.constant;

import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author baizhichao
 */
public enum TradeStatus implements IntEnum {
    UNPAID(0),

    PAID(10),

    CLOSE(20);

    private TradeStatus(int intValue) {
        this.intValue = intValue;
    }

    private int intValue;

    @Override
    @JsonValue
    public int getIntValue() {
        return intValue;
    }

    @Override
    public boolean isNull() {
        return false;
    }
}
