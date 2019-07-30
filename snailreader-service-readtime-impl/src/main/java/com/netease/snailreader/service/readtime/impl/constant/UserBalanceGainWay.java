package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author baizhichao
 */
public enum UserBalanceGainWay implements IntEnum {

    //模拟购买时长，不展示给用户(不展示给用户的值设定为<=-100)
    PAY_READ_TIME_WITHHOLD(-101, "支付购买时长(自动续费)"),

    PAY_READ_TIME(-100, "支付购买时长"),

    TRANSFER_IN(-2, "账号余额迁移"),

    TRANSFER_OUT(-1, "账号余额迁移"),

    RECHARGE(1, "充值"),

    BUY_COIN(2, "购买蜗牛壳"),

    BUY_READ_TIME(3, "购买时长"),

    UNLOCK_READ_TIME(4, "解锁当天时长"),

    AUTO_UNLOCK_READ_TIME(5, "自动解锁当天时长"),

    BUY_SHARE_READ(6, "购买共读"),

    WATCH_SHARE_READ(7, "付费围观共读"),

    RECHARGE_REFUND(10, "退款"),

    ACTIVITY_PAY(20, "活动支付"),

    BUY_COUPON(21, "购买礼品卡"),

    BUY_COURSE(22, "购买书评课程"),

    ;

    private UserBalanceGainWay(int intValue, String description) {
        this.intValue = intValue;
        this.description = description;
    }

    private int intValue;

    private String description;

    @Override
    public int getIntValue() {
        return intValue;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public boolean isNull() {
        return false;
    }

    public boolean is(int intValue) {
        return getIntValue() == intValue;
    }
}
