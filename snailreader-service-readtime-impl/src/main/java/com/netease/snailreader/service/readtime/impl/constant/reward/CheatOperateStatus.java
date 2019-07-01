package com.netease.snailreader.service.readtime.impl.constant.reward;

import com.netease.snailreader.common.component.enumeration.IntEnum;

public enum CheatOperateStatus implements IntEnum {
    //维持原判
    KEEP(0),

    //收益发放
    PASS(1),

    //违规成立
    CLEAR(2);

    private int status;

    CheatOperateStatus(int status) {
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
