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

    private int dayTime;

    private long createTime;

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getRelateUserId() {
        return relateUserId;
    }

    public void setRelateUserId(long relateUserId) {
        this.relateUserId = relateUserId;
    }

    public long getBookId() {
        return bookId;
    }

    public void setBookId(long bookId) {
        this.bookId = bookId;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getSourceId() {
        return sourceId;
    }

    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }

    public String getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(String relatedId) {
        this.relatedId = relatedId;
    }

    public int getGainMoney() {
        return gainMoney;
    }

    public void setGainMoney(int gainMoney) {
        this.gainMoney = gainMoney;
    }

    public int getDayTime() {
        return dayTime;
    }

    public void setDayTime(int dayTime) {
        this.dayTime = dayTime;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
}
