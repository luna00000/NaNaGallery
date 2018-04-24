package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author baizhichao
 */
public enum BookExchangeType implements IntEnum {

    //正常兑换
    NORMAL(0),

    //买时长赠送电子书活动
    ACTIVITY_BUY_READ_TIME_GIVE_AWAY_E_BOOK(1),

    //共读奖励免费书
    SHARE_READ_AWARD(3),

    //随兑换码赠送的免费书
    GIFT_CODE_AWARD(4);

    private BookExchangeType(int intValue) {
        this.intValue = intValue;
    }

    private int intValue;

    @Override
    public int getIntValue() {
        return intValue;
    }

    @Override
    public boolean isNull() {
        return false;
    }

    public static BookExchangeType of(int code) {
        for (BookExchangeType bookExchangeType : BookExchangeType.values()) {
            if (code == bookExchangeType.getIntValue()) {
                return bookExchangeType;
            }
        }
        return null;
    }
}
