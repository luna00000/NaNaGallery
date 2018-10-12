package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author xuqiang
 * <p>
 * 签约状态
 */
public enum ContractStatus implements IntEnum {

    // 已解约
    INVALID(-1),

    // 已创建，未确认
    CREATE(0),

    // 已签约
    VALID(1);

    private int intValue;

    ContractStatus(int intValue) {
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
