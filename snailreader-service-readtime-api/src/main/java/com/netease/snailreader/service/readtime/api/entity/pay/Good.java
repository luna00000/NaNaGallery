package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author xuqiang
 * <p>
 * Good super class
 */
public class Good implements Serializable {

    private static final long serialVersionUID = 174326784677364518L;

    /**
     * itunesId用于Apple内购和华为海外内购
     */
    private String itunesId;

    private String title;

    private String imageUrl;

    private int money;

    private int orderIndex;

    private int status;

    private String clientPlatform;

    private String clientVersions;

    private String channelId;

    private long startTime;

    private long endTime;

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

    public int getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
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
}
