package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author xuqiang
 * @since 2019-05-07
 */
public enum OutTradeStatus implements IntEnum {

    // 无效或已删除
    DELETED(-1),

    // 已完成
    COMPLETE(10),

    // 延迟到账
    POSTPONE(20),

    ;

    private int intValue;

    OutTradeStatus(int intValue) {
        this.intValue = intValue;
    }

    @Override
    public int getIntValue() {
        return intValue;
    }

    @Override
    public boolean isNull() {
        return false;
    }
}
