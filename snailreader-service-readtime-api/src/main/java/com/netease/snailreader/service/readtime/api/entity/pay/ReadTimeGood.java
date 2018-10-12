package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * @author baizhichao
 */
public class ReadTimeGood implements Serializable {
    private static final long serialVersionUID = -3488461087578747237L;

    private long goodId;

    private String itunesId;

    private String title;

    private String imageUrl;

    /**
     * 标记图片url，一般用于活动强调突出
     */
    private String markImageUrl;

    private int days;

    private int money;

    private int originalMoney;

    private int orderIndex;

    private int status;

    private String clientPlatform;

    private String clientVersions;

    private String channelId;

    private long startTime;

    private long endTime;

    private String userGroupIds;

    private boolean withhold;

    public long getGoodId() {
        return goodId;
    }

    public void setGoodId(long goodId) {
        this.goodId = goodId;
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

    public String getMarkImageUrl() {
        return markImageUrl;
    }

    public void setMarkImageUrl(String markImageUrl) {
        this.markImageUrl = markImageUrl;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public int getMoney() {
        return money;
    }

    public void setMoney(int money) {
        this.money = money;
    }

    public int getOriginalMoney() {
        return originalMoney;
    }

    public void setOriginalMoney(int originalMoney) {
        this.originalMoney = originalMoney;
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

    public String getUserGroupIds() {
        return userGroupIds;
    }

    public void setUserGroupIds(String userGroupIds) {
        this.userGroupIds = userGroupIds;
    }

    public boolean isAutoRenewable() {
        return (getItunesId() != null && getItunesId().contains("_renewable")) || isWithhold();
    }

    @JsonIgnore
    public Set<Long> getUserGroupIdsSet() {
        if (getUserGroupIds() == null) {
            return Collections.emptySet();
        }

        Set<Long> set = new HashSet<>();
        for (String part : getUserGroupIds().split(",")) {
            if (part.matches("\\d+")) {
                set.add(Long.valueOf(part));
            }
        }
        return set;
    }

    public boolean isWithhold() {
        return withhold;
    }

    public void setWithhold(boolean withhold) {
        this.withhold = withhold;
    }
}
