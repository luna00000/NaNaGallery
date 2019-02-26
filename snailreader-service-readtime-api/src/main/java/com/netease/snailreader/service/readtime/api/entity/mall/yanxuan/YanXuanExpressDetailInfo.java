package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;
import java.util.List;

/**
 * @author baizhichao
 */
public class YanXuanExpressDetailInfo implements Serializable {
    private static final long serialVersionUID = 5629225782514740129L;

    private String expressCompany;

    private String expressNo;

    private List<YanXuanOrderSku> skus;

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

    public List<YanXuanOrderSku> getSkus() {
        return skus;
    }

    public void setSkus(List<YanXuanOrderSku> skus) {
        this.skus = skus;
    }
}
