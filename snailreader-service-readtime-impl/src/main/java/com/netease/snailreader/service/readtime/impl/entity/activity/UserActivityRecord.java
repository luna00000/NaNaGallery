package com.netease.snailreader.service.readtime.impl.entity.activity;

import java.io.Serializable;

import com.netease.snailreader.common.ext.mybatis.annotation.KeyProperty;

/**
 * Created On 06/02 2017
 * 用户参与活动记录
 *
 * @author hzpengjunjian@corp.netease.com
 */
public class UserActivityRecord implements Serializable {

    private static final long serialVersionUID = -665897328439274552L;

    @KeyProperty
    private long id;

    private long userId;

    private String deviceId;

    private String activityCode;

    /**
     * 额外信息，可以是JSON或简单的字符串
     */
    private String extraInfo;

    /**
     * 关联某个资源的Id，具体关联什么由活动而定
     */
    private String relatedId;

    private long createTime;

    private long updateTime;

    private int status;

    public UserActivityRecord() {
    }

    public UserActivityRecord(long userId, String activityCode, String extraInfo, String relatedId, int status) {
        this.userId = userId;
        this.activityCode = activityCode;
        this.extraInfo = extraInfo;
        this.relatedId = relatedId;
        this.status = status;
        long time = System.currentTimeMillis();
        this.createTime = time;
        this.updateTime = time;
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

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getActivityCode() {
        return activityCode;
    }

    public void setActivityCode(String activityCode) {
        this.activityCode = activityCode;
    }

    public String getExtraInfo() {
        return extraInfo;
    }

    public void setExtraInfo(String extraInfo) {
        this.extraInfo = extraInfo;
    }

    public String getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(String relatedId) {
        this.relatedId = relatedId;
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

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}
