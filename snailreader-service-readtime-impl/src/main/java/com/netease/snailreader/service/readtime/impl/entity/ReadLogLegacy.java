package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class ReadLogLegacy implements Serializable {
    private static final long serialVersionUID = -5093014052351608257L;

    private long userId;

    private long totalReadTimes;

    private long fromUserId;

    private long createTime;

    private long freeReadTimes;

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getTotalReadTimes() {
        return totalReadTimes;
    }

    public void setTotalReadTimes(long totalReadTimes) {
        this.totalReadTimes = totalReadTimes;
    }

    public long getFromUserId() {
        return fromUserId;
    }

    public void setFromUserId(long fromUserId) {
        this.fromUserId = fromUserId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getFreeReadTimes() {
        return freeReadTimes;
    }

    public void setFreeReadTimes(long freeReadTimes) {
        this.freeReadTimes = freeReadTimes;
    }
}
