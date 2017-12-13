package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class UserCoin implements Serializable {
    private static final long serialVersionUID = 7317118883603750818L;

    private long userId;

    private String platform;

    private int coinType;

    //蜗牛币，1蜗牛壳=100蜗牛币
    private int coins;

    private long createTime;

    private long updateTime;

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

    public int getCoins() {
        return coins;
    }

    public void setCoins(int coins) {
        this.coins = coins;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }
}
