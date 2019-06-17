package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author xuqiang
 * @since 2019-05-07
 */
public class OutBuyRequest implements Serializable {

    private static final long serialVersionUID = -2326338272145542835L;

    private String partnerId;

    private String outTradeNo;

    private long userId;

    private int money;

    private int amount;

    private long goodId;

    private int days;

    private long payTime;

    private int tradeStatus;

    private int tradeType = 1;

    private String relatedId;

    private String attachInfo;

    public OutBuyRequest() {
    }

    public OutBuyRequest(String partnerId, String outTradeNo, long userId, int money, int amount, long goodId, int days,
                         long payTime, int tradeStatus, int tradeType) {
        this.partnerId = partnerId;
        this.outTradeNo = outTradeNo;
        this.userId = userId;
        this.money = money;
        this.amount = amount;
        this.goodId = goodId;
        this.days = days;
        this.payTime = payTime;
        this.tradeStatus = tradeStatus;
        this.tradeType = tradeType;
    }

    public String getPartnerId() {
        return partnerId;
    }

    public OutBuyRequest setPartnerId(String partnerId) {
        this.partnerId = partnerId;
        return this;
    }

    public String getOutTradeNo() {
        return outTradeNo;
    }

    public OutBuyRequest setOutTradeNo(String outTradeNo) {
        this.outTradeNo = outTradeNo;
        return this;
    }

    public long getUserId() {
        return userId;
    }

    public OutBuyRequest setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    public int getMoney() {
        return money;
    }

    public OutBuyRequest setMoney(int money) {
        this.money = money;
        return this;
    }

    public int getAmount() {
        return amount;
    }

    public OutBuyRequest setAmount(int amount) {
        this.amount = amount;
        return this;
    }

    public long getGoodId() {
        return goodId;
    }

    public OutBuyRequest setGoodId(long goodId) {
        this.goodId = goodId;
        return this;
    }

    public int getDays() {
        return days;
    }

    public OutBuyRequest setDays(int days) {
        this.days = days;
        return this;
    }

    public long getPayTime() {
        return payTime;
    }

    public OutBuyRequest setPayTime(long payTime) {
        this.payTime = payTime;
        return this;
    }

    public int getTradeStatus() {
        return tradeStatus;
    }

    public OutBuyRequest setTradeStatus(int tradeStatus) {
        this.tradeStatus = tradeStatus;
        return this;
    }

    public int getTradeType() {
        return tradeType;
    }

    public OutBuyRequest setTradeType(int tradeType) {
        this.tradeType = tradeType;
        return this;
    }

    public String getRelatedId() {
        return relatedId;
    }

    public OutBuyRequest setRelatedId(String relatedId) {
        this.relatedId = relatedId;
        return this;
    }

    public String getAttachInfo() {
        return attachInfo;
    }

    public OutBuyRequest setAttachInfo(String attachInfo) {
        this.attachInfo = attachInfo;
        return this;
    }
}
