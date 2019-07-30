package com.netease.snailreader.service.readtime.api.entity.free;

import java.io.Serializable;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class FreeLocation implements Serializable {

    private static final long serialVersionUID = 3233783603888221383L;

    private Long id;

    private String title;

    private String description;

    private String location;

    private String address;

    private String imageUrl;

    private String type;

    @JsonIgnore
    private String coordinate;

    @JsonIgnore
    private String macAddr;

    @JsonIgnore
    private Long startTime;

    @JsonIgnore
    private Long endTime;

    @JsonIgnore
    private String remark;

    @JsonIgnore
    private String attachInfo;

    private Integer status;

    private Long createTime;

    private String cityNativeCode;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCoordinate() {
        return coordinate;
    }

    public void setCoordinate(String coordinate) {
        this.coordinate = coordinate;
    }

    public String getMacAddr() {
        return macAddr;
    }

    public void setMacAddr(String macAddr) {
        this.macAddr = macAddr;
    }

    public String getAttachInfo() {
        return attachInfo;
    }

    public void setAttachInfo(String attachInfo) {
        this.attachInfo = attachInfo;
    }

    public Long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Long createTime) {
        this.createTime = createTime;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Long getStartTime() {
        return startTime;
    }

    public void setStartTime(Long startTime) {
        this.startTime = startTime;
    }

    public Long getEndTime() {
        return endTime;
    }

    public void setEndTime(Long endTime) {
        this.endTime = endTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getStatus() {
        if (status != FreeLocationStatus.NOMAL.getStatus()) {
            return status;
        }
        long time = System.currentTimeMillis();
        if (this.startTime > time) {
            return FreeLocationStatus.PRE.getStatus();
        }
        if (this.endTime < time && this.endTime > 0) {
            return FreeLocationStatus.DEL.getStatus();
        }
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getCityNativeCode() {
        return cityNativeCode;
    }

    public void setCityNativeCode(String cityNativeCode) {
        this.cityNativeCode = cityNativeCode;
    }

    @JsonIgnore
    public Set<String> getMacSet() {
        if (macAddr == null) {
            return new HashSet<String>();
        }
        return new HashSet<String>(Arrays.asList(macAddr.split(",")));
    }
}

enum FreeLocationStatus {

    //正常
    NOMAL(0),

    //未开始
    PRE(1),

    //已过期
    DEL(-1);

    private FreeLocationStatus(int status) {
        this.status = status;
    }

    private int status;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}
