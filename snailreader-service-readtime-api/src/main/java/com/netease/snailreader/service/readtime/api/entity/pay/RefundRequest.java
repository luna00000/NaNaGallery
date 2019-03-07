package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author xuqiang
 * @since 2019-03-07
 */
public class RefundRequest implements Serializable {

    private static final long serialVersionUID = 1735554444295406536L;

    private long userId;

    private String tradeNo;

    private int money;

    private int totalMoney;

    private String payMethod;

    private int type;

    private String reason;

    private String relatedId;

    private String attachInfo;

    public long getUserId() {
        return userId;
    }

    public RefundRequest setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    public String getTradeNo() {
        return tradeNo;
    }

    public RefundRequest setTradeNo(String tradeNo) {
        this.tradeNo = tradeNo;
        return this;
    }

    public int getMoney() {
        return money;
    }

    public RefundRequest setMoney(int money) {
        this.money = money;
        return this;
    }

    public int getTotalMoney() {
        return totalMoney;
    }

    public RefundRequest setTotalMoney(int totalMoney) {
        this.totalMoney = totalMoney;
        return this;
    }

    public String getPayMethod() {
        return payMethod;
    }

    public RefundRequest setPayMethod(String payMethod) {
        this.payMethod = payMethod;
        return this;
    }

    public int getType() {
        return type;
    }

    public RefundRequest setType(int type) {
        this.type = type;
        return this;
    }

    public String getReason() {
        return reason;
    }

    public RefundRequest setReason(String reason) {
        this.reason = reason;
        return this;
    }

    public String getRelatedId() {
        return relatedId;
    }

    public RefundRequest setRelatedId(String relatedId) {
        this.relatedId = relatedId;
        return this;
    }

    public String getAttachInfo() {
        return attachInfo;
    }

    public RefundRequest setAttachInfo(String attachInfo) {
        this.attachInfo = attachInfo;
        return this;
    }
}
