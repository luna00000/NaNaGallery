package com.netease.snailreader.service.readtime.api.entity;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class UserCoinExpireInfo implements Serializable {
    private static final long serialVersionUID = 340585228239013305L;

    private long userId;

    private String platform;

    private long nextExpireTime;

    private long nextExpireCoins;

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

    public long getNextExpireTime() {
        return nextExpireTime;
    }

    public void setNextExpireTime(long nextExpireTime) {
        this.nextExpireTime = nextExpireTime;
    }

    public long getNextExpireCoins() {
        return nextExpireCoins;
    }

    public void setNextExpireCoins(long nextExpireCoins) {
        this.nextExpireCoins = nextExpireCoins;
    }
}
