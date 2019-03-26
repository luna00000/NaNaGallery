package com.netease.snailreader.service.readtime.api.entity.mall;

import java.io.Serializable;

public class MallRefundRequest implements Serializable {
    private static final long serialVersionUID = -2418771659088125904L;

    private long orderId;

    private String skuId;

    private int count;

    private String refundReason;

    private String refundReasonDesc;

    private String picUrls;

    public long getOrderId() {
        return orderId;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }

    public String getSkuId() {
        return skuId;
    }

    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public String getRefundReason() {
        return refundReason;
    }

    public void setRefundReason(String refundReason) {
        this.refundReason = refundReason;
    }

    public String getRefundReasonDesc() {
        return refundReasonDesc;
    }

    public void setRefundReasonDesc(String refundReasonDesc) {
        this.refundReasonDesc = refundReasonDesc;
    }

    public String getPicUrls() {
        return picUrls;
    }

    public void setPicUrls(String picUrls) {
        this.picUrls = picUrls;
    }
}
