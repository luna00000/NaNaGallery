package com.netease.snailreader.service.readtime.impl.constant.reward;

import com.netease.snailreader.common.component.enumeration.IntEnum;

public enum CashOutStatus implements IntEnum {
    //待操作
    PENDING(0),

    //已通过
    PASS(1),

    //已驳回
    DENY(2),

    //删除
    DELETE(-1);

    private int status;

    CashOutStatus(int status) {
        this.status = status;
    }

    @Override
    public int getIntValue() {
        return status;
    }

    @Override
    public boolean isNull() {
        return false;
    }
}
