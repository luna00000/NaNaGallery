package com.netease.snailreader.service.readtime.api.entity.userBalance;

import java.io.Serializable;

public class UserBalanceRequest implements Serializable {
    private static final long serialVersionUID = 5308090506243547924L;

    private long userId;

    private String activityCode;

    private String deviceId;

    private String extraInfo;

    private String relatedId;

    private int status;

    private String payPlatform;

    private int payMoney;

    private String payDescription;

    public long getUserId() {
        return userId;
    }

    public UserBalanceRequest setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    public String getActivityCode() {
        return activityCode;
    }

    public UserBalanceRequest setActivityCode(String activityCode) {
        this.activityCode = activityCode;
        return this;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public UserBalanceRequest setDeviceId(String deviceId) {
        this.deviceId = deviceId;
        return this;
    }

    public String getExtraInfo() {
        return extraInfo;
    }

    public UserBalanceRequest setExtraInfo(String extraInfo) {
        this.extraInfo = extraInfo;
        return this;
    }

    public String getRelatedId() {
        return relatedId;
    }

    public UserBalanceRequest setRelatedId(String relatedId) {
        this.relatedId = relatedId;
        return this;
    }

    public int getStatus() {
        return status;
    }

    public UserBalanceRequest setStatus(int status) {
        this.status = status;
        return this;
    }

    public String getPayPlatform() {
        return payPlatform;
    }

    public UserBalanceRequest setPayPlatform(String payPlatform) {
        this.payPlatform = payPlatform;
        return this;
    }

    public int getPayMoney() {
        return payMoney;
    }

    public UserBalanceRequest setPayMoney(int payMoney) {
        this.payMoney = payMoney;
        return this;
    }

    public String getPayDescription() {
        return payDescription;
    }

    public UserBalanceRequest setPayDescription(String payDescription) {
        this.payDescription = payDescription;
        return this;
    }
}
