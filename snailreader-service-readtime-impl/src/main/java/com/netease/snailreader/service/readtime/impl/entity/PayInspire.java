package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;
import java.util.UUID;

/**
 * @author baizhichao
 */
public class PayInspire implements Serializable {
    private static final long serialVersionUID = -4258248275050248784L;

    private long id;

    private String token;

    private long userId;

    private String platform;

    private long goodId;

    private int coins;

    private long createTime;

    private long updateTime;

    private int status;

    private String relatedId;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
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

    public long getGoodId() {
        return goodId;
    }

    public void setGoodId(long goodId) {
        this.goodId = goodId;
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

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(String relatedId) {
        this.relatedId = relatedId;
    }

    public boolean isUsed() {
        return getStatus() == 1;
    }

    public static PayInspire newInstance(long userId, String platform, long goodId, int coins) {
        PayInspire payInspire = new PayInspire();
        payInspire.setToken(UUID.randomUUID().toString());
        payInspire.setUserId(userId);
        payInspire.setPlatform(platform);
        payInspire.setGoodId(goodId);
        payInspire.setCoins(coins);
        long time = System.currentTimeMillis();
        payInspire.setCreateTime(time);
        payInspire.setUpdateTime(time);
        return payInspire;
    }
}
