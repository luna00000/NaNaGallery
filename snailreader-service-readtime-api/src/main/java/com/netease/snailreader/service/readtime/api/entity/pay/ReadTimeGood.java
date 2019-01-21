package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * @author baizhichao
 */
public class ReadTimeGood implements Good, Serializable {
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

    private String tag;

    private String description;

    private boolean defaultOption;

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

    public long getGoodId() {
        return goodId;
    }

    public void setGoodId(long goodId) {
        this.goodId = goodId;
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

    public String getUserGroupIds() {
        return userGroupIds;
    }

    public void setUserGroupIds(String userGroupIds) {
        this.userGroupIds = userGroupIds;
    }

    public boolean isAutoRenewable() {
        return (getItunesId() != null && getItunesId().contains("_renewable")) || isWithhold();
    }

    public int getOriginalMoney() {
        return originalMoney;
    }

    public void setOriginalMoney(int originalMoney) {
        this.originalMoney = originalMoney;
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

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isDefaultOption() {
        return defaultOption;
    }

    public void setDefaultOption(boolean defaultOption) {
        this.defaultOption = defaultOption;
    }
}
