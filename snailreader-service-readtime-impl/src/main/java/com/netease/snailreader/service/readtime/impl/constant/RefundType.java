package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author xuqiang
 */
public enum RefundType implements IntEnum {

    USER_CANCEL_ORDER(1),

    AFTER_SALE_REFUND(2),

    ;

    int value;

    RefundType(int value) {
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
