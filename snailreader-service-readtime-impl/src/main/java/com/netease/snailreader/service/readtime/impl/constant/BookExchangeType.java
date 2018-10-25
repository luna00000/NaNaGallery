package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author baizhichao
 */
public enum BookExchangeType implements IntEnum {

    //匿名转登录复制
    TRANSFER_COPY(-2),

    //针对买时长送电子书兑换的非常规操作，如兑换记录写在匿名账号下，申请同步到登录账号
    LEGACY(-1),

    //正常兑换
    NORMAL(0),

    //买时长赠送电子书活动
    ACTIVITY_BUY_READ_TIME_GIVE_AWAY_E_BOOK(1),

    //兑换打折活动
    ACTIVITY_EXCHANGE_DISCOUNT(2),

    //共读奖励免费书
    SHARE_READ_AWARD(3),

    //随兑换码赠送的免费书
    GIFT_CODE_AWARD(4),

    //分享送书
    SHARE_GRANT_BOOK(5);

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
