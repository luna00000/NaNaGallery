package com.netease.snailreader.service.readtime.api.entity.mall;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * @author xuqiang
 * @since 2019-03-04
 */
public class MallOrderExpress implements Serializable {

    private static final long serialVersionUID = 1685763104047866359L;

    private long id;

    private long userId;

    private long orderId;

    private String packageId;

    private String expressCompany;

    private String expressNo;

    @JsonIgnore
    private String expressTrack;

    @JsonIgnore
    private long createTime;

    @JsonIgnore
    private long updateTime;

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

    public long getOrderId() {
        return orderId;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }

    public String getPackageId() {
        return packageId;
    }

    public void setPackageId(String packageId) {
        this.packageId = packageId;
    }

    public String getExpressCompany() {
        return expressCompany;
    }

    public void setExpressCompany(String expressCompany) {
        this.expressCompany = expressCompany;
    }

    public String getExpressNo() {
        return expressNo;
    }

    public void setExpressNo(String expressNo) {
        this.expressNo = expressNo;
    }

    public String getExpressTrack() {
        return expressTrack;
    }

    public void setExpressTrack(String expressTrack) {
        this.expressTrack = expressTrack;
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
