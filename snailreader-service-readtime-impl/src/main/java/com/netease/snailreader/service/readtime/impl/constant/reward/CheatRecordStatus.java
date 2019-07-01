package com.netease.snailreader.service.readtime.impl.constant.reward;

import com.netease.snailreader.common.component.enumeration.IntEnum;

public enum CheatRecordStatus implements IntEnum {
    //待操作
    PENDING(0),

    //审核通过
    PASS(1),

    //审核驳回
    CLEAR(2);

    private int status;

    CheatRecordStatus(int status) {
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
