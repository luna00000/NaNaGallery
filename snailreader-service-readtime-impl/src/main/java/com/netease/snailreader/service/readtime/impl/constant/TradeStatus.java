package com.netease.snailreader.service.readtime.impl.constant;

import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author baizhichao
 */
public enum TradeStatus implements IntEnum {
    //未付款
    UNPAID(0),

    //已付款, 且处理完毕
    PAID(10),

    //超时未支付关闭
    CLOSE(20),

    //用户主动取消（商城中使用）
    CANCEL(21),

    //退款
    REFUND(30),

    //已发货（商城中使用）
    DELIVERED(40),

    //已收货（商城中使用）
    RECEIVED(50),

    ;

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
