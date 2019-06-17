package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

import com.netease.snailreader.common.ext.mybatis.annotation.KeyProperty;

/**
 * @author baizhichao
 */
public class UserBalanceRecord implements Serializable {
    private static final long serialVersionUID = -7331873772251948483L;

    @KeyProperty
    private long id;

    private long userId;

    private String platform;

    private String deviceId;

    private int gainMoney;

    private int gainWay;

    private String relatedId;

    private int oldBalance;

    private int newBalance;

    private long createTime;

    private String description;

    private long goodId;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public int getGainMoney() {
        return gainMoney;
    }

    public void setGainMoney(int gainMoney) {
        this.gainMoney = gainMoney;
    }

    public int getGainWay() {
        return gainWay;
    }

    public void setGainWay(int gainWay) {
        this.gainWay = gainWay;
    }

    public String getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(String relatedId) {
        this.relatedId = relatedId;
    }

    public int getOldBalance() {
        return oldBalance;
    }

    public void setOldBalance(int oldBalance) {
        this.oldBalance = oldBalance;
    }

    public int getNewBalance() {
        return newBalance;
    }

    public void setNewBalance(int newBalance) {
        this.newBalance = newBalance;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getGoodId() {
        return goodId;
    }

    public void setGoodId(long goodId) {
        this.goodId = goodId;
    }
}
