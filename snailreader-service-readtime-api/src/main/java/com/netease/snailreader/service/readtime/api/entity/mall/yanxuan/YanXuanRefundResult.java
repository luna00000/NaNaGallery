package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;
import java.util.List;

/**
 * @author baizhichao
 */
public class YanXuanRefundResult implements Serializable {
    private static final long serialVersionUID = -4246209842454194573L;

    private String applyId;

    private String orderId;

    private List<YanXuanApplySku> applySkuList;

    private int returnType;

    private int status;

    private String denyReason;

    public String getApplyId() {
        return applyId;
    }

    public void setApplyId(String applyId) {
        this.applyId = applyId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public List<YanXuanApplySku> getApplySkuList() {
        return applySkuList;
    }

    public void setApplySkuList(List<YanXuanApplySku> applySkuList) {
        this.applySkuList = applySkuList;
    }

    public int getReturnType() {
        return returnType;
    }

    public void setReturnType(int returnType) {
        this.returnType = returnType;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getDenyReason() {
        return denyReason;
    }

    public void setDenyReason(String denyReason) {
        this.denyReason = denyReason;
    }
}
