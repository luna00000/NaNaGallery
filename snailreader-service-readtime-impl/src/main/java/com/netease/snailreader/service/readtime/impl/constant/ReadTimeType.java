package com.netease.snailreader.service.readtime.impl.constant;

import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author baizhichao
 */
public enum ReadTimeType implements IntEnum {
    /*计时型*/
    COUNT_DOWN(0),

    /*截止日期型*/
    DEAD_LINE(1);

    private ReadTimeType(int intValue) {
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
