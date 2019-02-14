package com.netease.snailreader.service.readtime.impl.constant;

import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author baizhichao
 */
public enum TradeStatus implements IntEnum {
    //未付款
    UNPAID(0),

    //已付款，但未处理（用于外部购买)
    PRE_PAID(9),

    //已付款, 且处理完毕
    PAID(10),

    //超时未支付关闭
    CLOSE(20),

    //退款
    REFUND(30);

    private TradeStatus(int intValue) {
        this.intValue = intValue;
    }

    private int intValue;

    @Override
    @JsonValue
    public int getIntValue() {
        return intValue;
    }

    @Override
    public boolean isNull() {
        return false;
    }
}
