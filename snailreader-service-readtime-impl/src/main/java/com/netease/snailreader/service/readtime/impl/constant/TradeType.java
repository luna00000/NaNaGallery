package com.netease.snailreader.service.readtime.impl.constant;

import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.StringEnum;

/**
 * @author xuqiang
 */
public enum TradeType implements StringEnum {

    // 蜗牛时长购买
    READ_TIME_TRADE("ReadTime", "WN"),

    // 充值
    RECHARGE_TRADE("Recharge", "CZ"),

    // 严选
    MALL_TRADE("Mall", "YX"),

    // 退款
    REFUND_TRADE("Refund", "TK"),

    //提现
    CASH_OUT("CashOut", "TX"),

    BOOK_REVIEW_COURSE("BookReviewCourse", "BC");

    private String value;

    private String prefix;

    TradeType(String value, String prefix) {
        this.value = value;
        this.prefix = prefix;
    }

    @Override
    @JsonValue
    public String getStringValue() {
        return value;
    }

    @Override
    public boolean isNull() {
        return false;
    }

    public String getPrefix() {
        return prefix;
    }

    public static TradeType parse(String value) {
        for (TradeType tradeType : values()) {
            if (tradeType.getStringValue().equalsIgnoreCase(value)) {
                return tradeType;
            }
        }
        return null;
    }
}