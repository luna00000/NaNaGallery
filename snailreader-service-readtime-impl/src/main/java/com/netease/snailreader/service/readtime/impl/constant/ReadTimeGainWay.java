package com.netease.snailreader.service.readtime.impl.constant;

import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author baizhichao
 */
public enum ReadTimeGainWay implements IntEnum {

    //时长迁移
    TRANSFER_IN(-51, ReadTimeType.DEAD_LINE),

    //时长迁移
    TRANSFER_OUT(-50, ReadTimeType.DEAD_LINE),

    //购买时长回收，不退款
    BUY_TAKE_BACK(-6, ReadTimeType.DEAD_LINE),

    //兑换码奖励时间收回
    GIFT_CODE_TAKE_BACK(-5, ReadTimeType.DEAD_LINE),

    //邀请码奖励时间收回
    INVITE_GIFT_TAKE_BACK(-4, ReadTimeType.DEAD_LINE),

    //iap找回
    IAP_RESTORE(-3, ReadTimeType.DEAD_LINE),

    //对用户的奖励或补偿
    AWARD(-2, ReadTimeType.DEAD_LINE),

    //调试或内部人员测试设置的时长
    DEBUG(-1, ReadTimeType.DEAD_LINE),

    //每日免费时长
    DAILY_GIFT(0, ReadTimeType.COUNT_DOWN),

    //支付购买
    BUY(1, ReadTimeType.DEAD_LINE),

    //余额购买
    BALANCE_BUY(2, ReadTimeType.DEAD_LINE),

    //解锁当天时长
    UNLOCK_BUY(3, ReadTimeType.DEAD_LINE),

    //自动解锁当天时长
    AUTO_UNLOCK_BUY(4, ReadTimeType.DEAD_LINE),

    //每日广告倒计时型免费时长
    DAILY_AD_GIFT(5, ReadTimeType.COUNT_DOWN),

    //广告截止型免费时长
    AD_GIFT(6, ReadTimeType.DEAD_LINE),

    //WEB每日免费时长
    DAILY_GIFT_WEB(10, ReadTimeType.DEAD_LINE),

    //首次发表书评
    FIRST_PUBLISH_BOOK_REVIEW(20, ReadTimeType.COUNT_DOWN),

    //发表书评（回答）被推荐
    TIMELINE_RECOMMEND_BOOK_REVIEW(21, ReadTimeType.DEAD_LINE),

    //发表书评(回答)被加入备选
    BOOK_REVIEW_ADDTO_STANDBY(22, ReadTimeType.DEAD_LINE),

    //点赞消费
    LIKE_CONSUME(30, ReadTimeType.COUNT_DOWN),

    //点赞收入
    LIKE_INCOME(31, ReadTimeType.COUNT_DOWN),

    //邀请码活动奖励
    ACTIVITY_GIFT_INVITE_CODE(40, ReadTimeType.DEAD_LINE),

    //兑换码活动奖励
    ACTIVITY_GIFT_GIFT_CODE(41, ReadTimeType.DEAD_LINE),

    //活动截止日期型
    ACTIVITY_DEADLINE(50, ReadTimeType.DEAD_LINE),

    //活动计时型
    ACTIVITY_COUNTDOWN(51, ReadTimeType.COUNT_DOWN),

    //外部平台购买
    OUT_BUY(60, ReadTimeType.DEAD_LINE),

    //外部平台赠送
    OUT_PRESENT(62, ReadTimeType.DEAD_LINE),

    ;

    private ReadTimeGainWay(int intValue, ReadTimeType type) {
        this.intValue = intValue;
        this.type = type;
    }

    private int intValue;

    private ReadTimeType type;

    @Override
    @JsonValue
    public int getIntValue() {
        return intValue;
    }

    public ReadTimeType getType() {
        return type;
    }

    @Override
    public boolean isNull() {
        return false;
    }
}
