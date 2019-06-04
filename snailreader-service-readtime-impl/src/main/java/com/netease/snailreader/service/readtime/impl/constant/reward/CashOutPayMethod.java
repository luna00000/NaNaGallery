package com.netease.snailreader.service.readtime.impl.constant.reward;

import com.netease.snailreader.common.component.enumeration.StringEnum;

public enum CashOutPayMethod implements StringEnum {
    WE_CHAT("WeChat");

    private String payMethod;

    CashOutPayMethod(String payMethod) {
        this.payMethod = payMethod;
    }

    @Override
    public String getStringValue() {
        return payMethod;
    }

    @Override
    public boolean isNull() {
        return false;
    }
}
