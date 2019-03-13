package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.netease.snailreader.service.readtime.api.util.Util;

/**
 * @author xuqiang
 * @since 2019-03-04
 */
public class YanXuanOrderPackageCallback implements Serializable {

    private static final long serialVersionUID = 333367788794272166L;

    private String orderId;

    private long packageId;

    private List<YanXuanExpressDetailInfo> expressDetailInfos;

    private String expCreateTime;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public long getPackageId() {
        return packageId;
    }

    public void setPackageId(long packageId) {
        this.packageId = packageId;
    }

    public List<YanXuanExpressDetailInfo> getExpressDetailInfos() {
        return expressDetailInfos;
    }

    public void setExpressDetailInfos(
            List<YanXuanExpressDetailInfo> expressDetailInfos) {
        this.expressDetailInfos = expressDetailInfos;
    }

    public String getExpCreateTime() {
        return expCreateTime;
    }

    public void setExpCreateTime(String expCreateTime) {
        this.expCreateTime = expCreateTime;
    }

    @JsonIgnore
    public long getExpCreateTimeInMillis() {
        return Util.parseTime(getExpCreateTime(), "yyyy-MM-dd hh:mm:ss");
    }
}
