package com.netease.snailreader.service.readtime.impl.entity.trade;

/**
 * @author xuqiang
 */
public enum TradeType {

    // 蜗牛时长购买
    READ_TIME_TRADE("WN"),

    // 充值
    RECHARGE_TRADE("CZ"),

    // 严选
    MALL_TRADE("YX"),

    // 退款
    REFUND_TRADE("TK"),

    //提现
    CASH_OUT("TX");

    private String prefix;

    TradeType(String prefix) {
        this.prefix = prefix;
    }

    public String getPrefix() {
        return prefix;
    }
}