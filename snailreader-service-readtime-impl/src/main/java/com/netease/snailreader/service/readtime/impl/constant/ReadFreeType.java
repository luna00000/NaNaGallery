package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author baizhichao
 */
public enum ReadFreeType implements IntEnum {
    //不免费
    NON_FREE(0, false),

    //非免费的定义在[0～10)，免费的定义在[10,

    //兑换书籍免费阅读
    EXCHANGE_FREE(10, true),

    //Wi-Fi或定位免费阅读
    LOCATION_FREE(11, true);

    public static int MIN_FREE_VALUE = EXCHANGE_FREE.getIntValue();

    private ReadFreeType(int intValue, boolean free) {
        this.intValue = intValue;
        this.free = free;
    }

    private int intValue;

    private boolean free;

    @Override
    public int getIntValue() {
        return intValue;
    }

    public boolean isFree() {
        return free;
    }

    @Override
    public boolean isNull() {
        return false;
    }
}
