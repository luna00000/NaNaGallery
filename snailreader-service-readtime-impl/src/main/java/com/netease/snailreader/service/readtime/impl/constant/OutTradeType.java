package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author xuqiang
 * @since 2019-05-07
 */
public enum OutTradeType implements IntEnum {

    // 外部购买时长（用户对时长是直接支付关系）
    READ_TIME_PAY(1),

    // 外部赠送时长（用户未对时长进行直接购买, 成本由合作商承担）
    READ_TIME_PRESENT(2),

    ;

    private int intValue;

    OutTradeType(int intValue) {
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
