package com.netease.snailreader.service.readtime.impl.entity.free;

import java.io.Serializable;

public class FreeLocationStatis implements Serializable {

    private static final long serialVersionUID = -9057099283559039892L;
    private long id;
    private long userId;
    private long freeLocationId;
    private int dayTime;
    private int readTimes;
    private int effectiveReadTimes;
    private int readWords;
    private long createTime;
    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }
    public long getUserId() {
        return userId;
    }
    public void setUserId(long userId) {
        this.userId = userId;
    }
    public long getFreeLocationId() {
        return freeLocationId;
    }
    public void setFreeLocationId(long freeLocationId) {
        this.freeLocationId = freeLocationId;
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
}
