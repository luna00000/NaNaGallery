package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class BuyReadTimeRequest implements Serializable {
    private static final long serialVersionUID = -2633676377541188445L;

    private long userId;

    private ReadTimeGood good;

    private String platform;

    private String deviceId;

    private boolean isUnlock;

    private boolean autoBuy;

    private String giftToken;

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public ReadTimeGood getGood() {
        return good;
    }

    public void setGood(ReadTimeGood good) {
        this.good = good;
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

    public boolean isUnlock() {
        return isUnlock;
    }

    public void setUnlock(boolean unlock) {
        isUnlock = unlock;
    }

    public boolean isAutoBuy() {
        return autoBuy;
    }

    public void setAutoBuy(boolean autoBuy) {
        this.autoBuy = autoBuy;
    }

    public String getGiftToken() {
        return giftToken;
    }

    public void setGiftToken(String giftToken) {
        this.giftToken = giftToken;
    }
}
