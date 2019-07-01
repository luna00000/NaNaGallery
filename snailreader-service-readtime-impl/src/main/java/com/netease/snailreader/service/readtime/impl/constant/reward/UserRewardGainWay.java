package com.netease.snailreader.service.readtime.impl.constant.reward;

import com.netease.snailreader.common.component.enumeration.StringEnum;

public enum UserRewardGainWay implements StringEnum {
    BOOK_REWARD("BookReward"),

    PASS_CHEAT("PassCheat"),

    REVERT_CHEAT("RevertCheat"),

    SHARE_READ_REWARD("ShareReadReward"),

    CASH_OUT("CashOut");

    private String gainWay;

    UserRewardGainWay(String gainWay) {
        this.gainWay = gainWay;
    }

    @Override
    public String getStringValue() {
        return gainWay;
    }

    @Override
    public boolean isNull() {
        return false;
    }
}
