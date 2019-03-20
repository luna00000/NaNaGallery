package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;

/**
 * @author xuqiang
 * @since 2019-03-05
 */
public class YanXuanOrderCancelCallback implements Serializable {

    private static final long serialVersionUID = 2415270863842909741L;

    private String orderId;

    private int cancelStatus;

    private String rejectReason;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public int getCancelStatus() {
        return cancelStatus;
    }

    public void setCancelStatus(int cancelStatus) {
        this.cancelStatus = cancelStatus;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }
}
