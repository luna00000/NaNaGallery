package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;
import java.util.List;

import com.netease.snailreader.service.readtime.api.util.Util;

/**
 * @author baizhichao
 */
public class YanXuanOrderPackage implements Serializable {
    private static final long serialVersionUID = -437917356748458737L;

    private String packageId;

    private String expressCompany;

    private String expressNo;

    private String expCreateTime;

    private String confirmTime;

    private String packageStatus;

    private List<YanXuanOrderSku> orderSkus;

    private List<YanXuanExpressDetailInfo> expressDetailInfos;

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

    public String getExpCreateTime() {
        return expCreateTime;
    }

    public long getExpCreateTimeMills() {
        return Util.parseTime(getExpCreateTime(), "yyyy-MM-dd hh:mm:ss");
    }

    public void setExpCreateTime(String expCreateTime) {
        this.expCreateTime = expCreateTime;
    }

    public String getConfirmTime() {
        return confirmTime;
    }

    public long getConfirmTimeMills() {
        return Util.parseTime(getConfirmTime(), "yyyy-MM-dd hh:mm:ss");
    }

    public void setConfirmTime(String confirmTime) {
        this.confirmTime = confirmTime;
    }

    public String getPackageStatus() {
        return packageStatus;
    }

    public void setPackageStatus(String packageStatus) {
        this.packageStatus = packageStatus;
    }

    public List<YanXuanOrderSku> getOrderSkus() {
        return orderSkus;
    }

    public void setOrderSkus(List<YanXuanOrderSku> orderSkus) {
        this.orderSkus = orderSkus;
    }

    public List<YanXuanExpressDetailInfo> getExpressDetailInfos() {
        return expressDetailInfos;
    }

    public void setExpressDetailInfos(List<YanXuanExpressDetailInfo> expressDetailInfos) {
        this.expressDetailInfos = expressDetailInfos;
    }
}
