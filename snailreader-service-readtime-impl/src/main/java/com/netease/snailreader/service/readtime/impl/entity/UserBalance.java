package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class UserBalance implements Serializable {
    private static final long serialVersionUID = -4663054756980927601L;

    private long userId;

    private String platform;

    private int balance;

    private long createTime;

    private long updateTime;

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public int getBalance() {
        return balance;
    }

    public void setBalance(int balance) {
        this.balance = balance;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }
}
