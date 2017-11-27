package com.netease.snailreader.service.readtime.impl.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author baizhichao
 */
public enum UserCoinType implements IntEnum {

    //免费的，阅读时长折算得来等
    FREELY(0, false),

    //计入成本的，购买得来等
    COSTLY(10, true);

    UserCoinType(int intValue, boolean cost) {
        this.intValue = intValue;
        this.cost = cost;
    }

    private int intValue;

    private boolean cost;

    @Override
    @JsonValue
    public int getIntValue() {
        return intValue;
    }

    public boolean isCost() {
        return cost;
    }

    @Override
    public boolean isNull() {
        return false;
    }

    @JsonCreator
    public static UserCoinType parse(int intValue) {
        for (UserCoinType type : values()) {
            if (type.getIntValue() == intValue) {
                return type;
            }
        }
        return null;
    }
}
