package com.netease.snailreader.service.readtime.api.entity.reward;

import java.io.Serializable;

public class RewardRequest implements Serializable {
    private static final long serialVersionUID = 339779795213846031L;

    private long userId;

    private long relateUserId;

    private long bookId;

    private String sourceType;

    private String sourceId;

    private String relatedId;

    private int gainMoney;
    
    private String gainWay;

    private int dayTime;

    private long createTime;

    public long getUserId() {
        return userId;
    }

    public RewardRequest setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    public long getRelateUserId() {
        return relateUserId;
    }

    public RewardRequest setRelateUserId(long relateUserId) {
        this.relateUserId = relateUserId;
        return this;
    }

    public long getBookId() {
        return bookId;
    }

    public RewardRequest setBookId(long bookId) {
        this.bookId = bookId;
        return this;
    }

    public String getSourceType() {
        return sourceType;
    }

    public RewardRequest setSourceType(String sourceType) {
        this.sourceType = sourceType;
        return this;
    }

    public String getSourceId() {
        return sourceId;
    }

    public RewardRequest setSourceId(String sourceId) {
        this.sourceId = sourceId;
        return this;
    }

    public String getRelatedId() {
        return relatedId;
    }

    public RewardRequest setRelatedId(String relatedId) {
        this.relatedId = relatedId;
        return this;
    }

    public int getGainMoney() {
        return gainMoney;
    }

    public RewardRequest setGainMoney(int gainMoney) {
        this.gainMoney = gainMoney;
        return this;
    }

    public String getGainWay() {
        return gainWay;
    }

    public RewardRequest setGainWay(String gainWay) {
        this.gainWay = gainWay;
        return this;
    }

    public int getDayTime() {
        return dayTime;
    }

    public RewardRequest setDayTime(int dayTime) {
        this.dayTime = dayTime;
        return this;
    }

    public long getCreateTime() {
        return createTime;
    }

    public RewardRequest setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }
}
