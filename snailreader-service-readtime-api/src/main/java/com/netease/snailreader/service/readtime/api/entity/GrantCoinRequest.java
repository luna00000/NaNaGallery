package com.netease.snailreader.service.readtime.api.entity;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class GrantCoinRequest implements Serializable {
    private static final long serialVersionUID = -7789174656241653510L;

    private long taskId;

    private long userId;

    private int grantCoins;

    private String operator;

    private String remark;

    private String message;

    private String platform;

    public long getTaskId() {
        return taskId;
    }

    public GrantCoinRequest setTaskId(long taskId) {
        this.taskId = taskId;
        return this;
    }

    public long getUserId() {
        return userId;
    }

    public GrantCoinRequest setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    public int getGrantCoins() {
        return grantCoins;
    }

    public GrantCoinRequest setGrantCoins(int grantCoins) {
        this.grantCoins = grantCoins;
        return this;
    }

    public String getOperator() {
        return operator;
    }

    public GrantCoinRequest setOperator(String operator) {
        this.operator = operator;
        return this;
    }

    public String getRemark() {
        return remark;
    }

    public GrantCoinRequest setRemark(String remark) {
        this.remark = remark;
        return this;
    }

    public String getMessage() {
        return message;
    }

    public GrantCoinRequest setMessage(String message) {
        this.message = message;
        return this;
    }

    public String getPlatform() {
        return platform;
    }

    public GrantCoinRequest setPlatform(String platform) {
        this.platform = platform;
        return this;
    }
}
