package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class RechargeGood implements Good, Serializable {
    private static final long serialVersionUID = 1081759771508175933L;

    private long rechargeGoodId;

    private String itunesId;

    private String title;

    private String imageUrl;

    private int money;

    private int orderIndex;

    private int status;

    private boolean defaultOption;

    private String clientPlatform;

    private String clientVersions;

    private String channelId;

    private long startTime;

    private long endTime;

    @Override
    public String getItunesId() {
        return itunesId;
    }

    @Override
    public void setItunesId(String itunesId) {
        this.itunesId = itunesId;
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public String getImageUrl() {
        return imageUrl;
    }

    @Override
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    @Override
    public int getMoney() {
        return money;
    }

    @Override
    public void setMoney(int money) {
        this.money = money;
    }

    @Override
    public int getOrderIndex() {
        return orderIndex;
    }

    @Override
    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }

    @Override
    public int getStatus() {
        return status;
    }

    @Override
    public void setStatus(int status) {
        this.status = status;
    }

    @Override
    public String getClientPlatform() {
        return clientPlatform;
    }

    @Override
    public void setClientPlatform(String clientPlatform) {
        this.clientPlatform = clientPlatform;
    }

    @Override
    public String getClientVersions() {
        return clientVersions;
    }

    @Override
    public void setClientVersions(String clientVersions) {
        this.clientVersions = clientVersions;
    }

    @Override
    public String getChannelId() {
        return channelId;
    }

    @Override
    public void setChannelId(String channelId) {
        this.channelId = channelId;
    }

    @Override
    public long getStartTime() {
        return startTime;
    }

    @Override
    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    @Override
    public long getEndTime() {
        return endTime;
    }

    @Override
    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public long getRechargeGoodId() {
        return rechargeGoodId;
    }

    public void setRechargeGoodId(long rechargeGoodId) {
        this.rechargeGoodId = rechargeGoodId;
    }

    public boolean isDefaultOption() {
        return defaultOption;
    }

    public void setDefaultOption(boolean defaultOption) {
        this.defaultOption = defaultOption;
    }
}
