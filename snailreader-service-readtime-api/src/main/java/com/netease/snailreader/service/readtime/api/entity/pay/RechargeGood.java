package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * @author baizhichao
 */
public class RechargeGood implements Serializable {
    private static final long serialVersionUID = 1081759771508175933L;

    private long rechargeGoodId;

    private String itunesId;

    private String title;

    private String imageUrl;

    private int money;

    @JsonIgnore
    private int status;

    private boolean defaultOption;

    private String clientPlatform;

    private String clientVersions;

    private String channelId;

    private long startTime;

    private long endTime;

    public long getRechargeGoodId() {
        return rechargeGoodId;
    }

    public void setRechargeGoodId(long rechargeGoodId) {
        this.rechargeGoodId = rechargeGoodId;
    }

    public String getItunesId() {
        return itunesId;
    }

    public void setItunesId(String itunesId) {
        this.itunesId = itunesId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public int getMoney() {
        return money;
    }

    public void setMoney(int money) {
        this.money = money;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public boolean isDefaultOption() {
        return defaultOption;
    }

    public void setDefaultOption(boolean defaultOption) {
        this.defaultOption = defaultOption;
    }

    public String getClientPlatform() {
        return clientPlatform;
    }

    public void setClientPlatform(String clientPlatform) {
        this.clientPlatform = clientPlatform;
    }

    public String getClientVersions() {
        return clientVersions;
    }

    public void setClientVersions(String clientVersions) {
        this.clientVersions = clientVersions;
    }

    public String getChannelId() {
        return channelId;
    }

    public void setChannelId(String channelId) {
        this.channelId = channelId;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    @JsonIgnore
    public boolean isAvailable() {
        long time = System.currentTimeMillis();
        return getStatus() == 0 && this.startTime <= time && (this.endTime >= time || this.endTime <= 0);
    }
}
