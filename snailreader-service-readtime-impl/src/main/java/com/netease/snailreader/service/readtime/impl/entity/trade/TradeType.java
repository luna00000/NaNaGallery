package com.netease.snailreader.service.readtime.impl.entity.trade;

/**
 * @author xuqiang
 */
public enum TradeType {

    READ_TIME_TRADE("WN"),

    RECHARGE_TRADE("CZ"),

    MALL_TRADE("YX"),

    REFUND_TRADE("TK"),

    ;

    private String prefix;

    TradeType(String prefix) {
        this.prefix = prefix;
    }

    public String getPrefix() {
        return prefix;
    }
}