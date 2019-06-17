package com.netease.snailreader.service.readtime.impl.constant.reward;

import com.netease.snailreader.common.component.enumeration.IntEnum;

public enum IdentityStatus implements IntEnum {
    //未认证
    Unauthorized(0),

    //审核中
    Auditing(1),

    //已认证
    Pass(2),

    //认证失败
    Fail(-1);

    private int identityStatus;

    IdentityStatus(int identityStatus) {
        this.identityStatus = identityStatus;
    }

    @Override
    public int getIntValue() {
        return identityStatus;
    }

    @Override
    public boolean isNull() {
        return false;
    }
}
