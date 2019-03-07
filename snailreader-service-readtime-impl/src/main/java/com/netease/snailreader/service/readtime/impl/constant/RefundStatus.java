package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author xuqiang
 */
public enum RefundStatus implements IntEnum {

    CREATE(0),

    SUCCESS(1),

    FAIL(2),

    ;

    int value;

    RefundStatus(int value) {
        this.value = value;
    }

    @Override
    public int getIntValue() {
        return value;
    }

    @Override
    public boolean isNull() {
        return false;
    }
}
