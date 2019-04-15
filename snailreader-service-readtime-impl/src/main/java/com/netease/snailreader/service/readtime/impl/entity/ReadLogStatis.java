package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class ReadLogStatis implements Serializable {

    private static final long serialVersionUID = -5326039041152443263L;

    private long userId;

    private long bookId;

    private int dayTime;

    private int readTimes;

    private int effectiveReadTimes;

    private int readWords;

    private long createTime;

    private long providerId;

    private long categoryId;

    private int gainCoinReadTimes;

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getBookId() {
        return bookId;
    }

    public void setBookId(long bookId) {
        this.bookId = bookId;
    }

    public int getDayTime() {
        return dayTime;
    }

    public void setDayTime(int dayTime) {
        this.dayTime = dayTime;
    }

    public int getReadTimes() {
        return readTimes;
    }

    public void setReadTimes(int readTimes) {
        this.readTimes = readTimes;
    }

    public int getEffectiveReadTimes() {
        return effectiveReadTimes;
    }

    public void setEffectiveReadTimes(int effectiveReadTimes) {
        this.effectiveReadTimes = effectiveReadTimes;
    }

    public int getReadWords() {
        return readWords;
    }

    public void setReadWords(int readWords) {
        this.readWords = readWords;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getProviderId() {
        return providerId;
    }

    public void setProviderId(long providerId) {
        this.providerId = providerId;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }

    public int getGainCoinReadTimes() {
        return gainCoinReadTimes;
    }

    public void setGainCoinReadTimes(int gainCoinReadTimes) {
        this.gainCoinReadTimes = gainCoinReadTimes;
    }
}
