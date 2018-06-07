package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author baizhichao
 */
public enum ReadFreeType implements IntEnum {
    //不免费
    NON_FREE(0),

    //兑换书籍免费阅读
    EXCHANGE_FREE(1),

    //Wi-Fi或定位免费阅读
    LOCATION_FREE(2);

    private ReadFreeType(int intValue) {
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
}
