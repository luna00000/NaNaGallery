package com.netease.snailreader.service.readtime.impl.entity.activity;

import java.io.Serializable;

public class UserGiftCode implements Serializable {
    private static final long serialVersionUID = 2188193251785267781L;

    private long id;

    private long userId;

    private String activityCode;

    private String giftCode;

    private long effectiveTime;

    private long expireTime;

    private long createTime;

    private int type;

    private int status;

    private String relatedId;

    public UserGiftCode() {
    }

    public UserGiftCode(long id, long userId, String activityCode, String giftCode, long effectiveTime, long expireTime,
                        long createTime, int type, int status) {
        this.id = id;
        this.userId = userId;
        this.activityCode = activityCode;
        this.giftCode = giftCode;
        this.effectiveTime = effectiveTime;
        this.expireTime = expireTime;
        this.createTime = createTime;
        this.type = type;
        this.status = status;
    }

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

    public String getActivityCode() {
        return activityCode;
    }

    public void setActivityCode(String activityCode) {
        this.activityCode = activityCode;
    }

    public String getGiftCode() {
        return giftCode;
    }

    public void setGiftCode(String giftCode) {
        this.giftCode = giftCode;
    }

    public long getEffectiveTime() {
        return effectiveTime;
    }

    public void setEffectiveTime(long effectiveTime) {
        this.effectiveTime = effectiveTime;
    }

    public long getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(long expireTime) {
        this.expireTime = expireTime;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(String relatedId) {
        this.relatedId = relatedId;
    }
}
