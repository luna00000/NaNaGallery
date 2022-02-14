package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author baizhichao
 */
public enum UserCoinGainWay implements IntEnum {

    //永不过期补偿（针对过期蜗牛壳的客诉，发放不过期免费蜗牛壳）[手动入库]
    COMPENSATE(-6),

    //免费过期
    EXPIRE(-5),

    //后台操作
    BACKEND_GRANT(-4),

    //作弊回收[手动入库]
    TAKE_BACK_CHEAT(-3),

    //账号余额迁移
    TRANSFER_IN(-2),

    //账号余额迁移
    TRANSFER_OUT(-1),

    //阅读时长转化
    READ_TIME_CONVERT(1),

    //兑换书籍
    EXCHANGE_BOOK(2),

    //余额购买
    BALANCE_BUY(3),

    //活动赠送蜗牛壳
    ACTIVITY_GIFT(10),

    // 共读奖励蜗牛壳
    SHARE_READ_AWARD(20),

    //支付激励
    PAY_INSPIRE(30),

    //购买赠送
    BUY_AWARD(40);

    private UserCoinGainWay(int intValue) {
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

    public boolean is(int intValue) {
        return getIntValue() == intValue;
    }
}
