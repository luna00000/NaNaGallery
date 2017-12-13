package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class UserCoinRecord implements Serializable {
    private static final long serialVersionUID = 1863579286116676100L;

    private long id;

    private long userId;

    private String platform;

    private int coinType;

    private String deviceId;

    private int gainCoins;

    private int gainWay;

    private String relatedId;

    private int oldCoins;

    private int newCoins;

    private long createTime;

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

    public int getCoinType() {
        return coinType;
    }

    public void setCoinType(int coinType) {
        this.coinType = coinType;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public int getGainCoins() {
        return gainCoins;
    }

    public void setGainCoins(int gainCoins) {
        this.gainCoins = gainCoins;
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

    public int getOldCoins() {
        return oldCoins;
    }

    public void setOldCoins(int oldCoins) {
        this.oldCoins = oldCoins;
    }

    public int getNewCoins() {
        return newCoins;
    }

    public void setNewCoins(int newCoins) {
        this.newCoins = newCoins;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
}
