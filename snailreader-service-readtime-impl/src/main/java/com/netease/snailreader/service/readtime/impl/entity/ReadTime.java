package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeGainWay;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeType;

/**
 * @author baizhichao
 */
public class ReadTime implements Serializable {
    private static final long serialVersionUID = 2404067097462262028L;

    @JsonIgnore
    private long id;

    @JsonIgnore
    private long userId;

    @JsonIgnore
    private String platform;

    @JsonIgnore
    private String deviceId;

    private int gainTimes;

    private ReadTimeGainWay gainWay;

    @JsonIgnore
    private String relatedId;

    @JsonIgnore
    private long createTime;

    private long startTime;

    private long endTime;

    private ReadTimeType type;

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

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public int getGainTimes() {
        return gainTimes;
    }

    public void setGainTimes(int gainTimes) {
        this.gainTimes = gainTimes;
    }

    public ReadTimeGainWay getGainWay() {
        return gainWay;
    }

    public void setGainWay(ReadTimeGainWay gainWay) {
        this.gainWay = gainWay;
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

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public ReadTimeType getType() {
        return type;
    }

    public void setType(ReadTimeType type) {
        this.type = type;
    }

    /**
     * @param startTime 阅读时长开始时间,调用方需保证传的时间是当天0时时间
     * @param endTime   阅读时长结束时间,调用方需保证传的时间是当天0时时间
     */
    public static ReadTime newInstance(long userId, String platform, String deviceId, long time,
                                       ReadTimeGainWay gainWay, String relatedId, int gainTimes, long startTime,
                                       long endTime) {
        ReadTime readTime = new ReadTime();
        readTime.setUserId(userId);
        readTime.setPlatform(platform);
        readTime.setDeviceId(deviceId);
        readTime.setGainTimes(gainTimes);
        readTime.setGainWay(gainWay);
        readTime.setRelatedId(relatedId);
        readTime.setCreateTime(time);
        readTime.setStartTime(startTime);
        readTime.setEndTime(endTime);
        readTime.setType(gainWay.getType());
        return readTime;
    }

    /**
     * @param startTime 阅读时长开始时间,调用方需保证传的时间是当天0时时间
     * @param endTime   阅读时长结束时间,调用方需保证传的时间是当天0时时间
     */
    public static ReadTime newInstance(ReadTimeTrade trade, long time, long startTime, long endTime) {
        ReadTime readTime = new ReadTime();
        readTime.setUserId(trade.getUserId());
        readTime.setPlatform(trade.getPlatform());
        readTime.setDeviceId(trade.getDeviceId());
        readTime.setGainTimes(0);
        ReadTimeGainWay gainWay = ReadTimeGainWay.BUY;
        readTime.setGainWay(gainWay);
        readTime.setRelatedId(String.valueOf(trade.getTradeId()));
        readTime.setCreateTime(time);
        readTime.setStartTime(startTime);
        readTime.setEndTime(endTime);
        readTime.setType(gainWay.getType());
        return readTime;
    }
}
