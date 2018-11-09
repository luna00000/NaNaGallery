package com.netease.snailreader.service.readtime.impl.entity.activity;

import java.io.Serializable;

public class UserGiftCodeGrant implements Serializable {
    private static final long serialVersionUID = -3017830362166704090L;

    private long id;

    private long userId;

    private long userGiftCodeId;

    private String operator;

    private String remark;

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

    public long getUserGiftCodeId() {
        return userGiftCodeId;
    }

    public void setUserGiftCodeId(long userGiftCodeId) {
        this.userGiftCodeId = userGiftCodeId;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
}
