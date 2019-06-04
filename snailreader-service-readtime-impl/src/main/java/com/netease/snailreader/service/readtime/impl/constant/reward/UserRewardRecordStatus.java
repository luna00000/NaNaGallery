package com.netease.snailreader.service.readtime.impl.constant.reward;

import com.netease.snailreader.common.component.enumeration.IntEnum;

public enum UserRewardRecordStatus implements IntEnum {
    //已打款记录
    VALID(0),

    //正常待发收益
    PENDING(1),

    //严重违规待人工处理款项
    VIOLATION(2),

    //人工审核清空款项
    INVALID(-1);

    private int status;

    UserRewardRecordStatus(int status) {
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
