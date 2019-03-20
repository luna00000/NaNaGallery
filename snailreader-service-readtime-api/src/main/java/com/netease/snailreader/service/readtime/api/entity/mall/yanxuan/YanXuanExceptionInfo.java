package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;

/**
 * @author xuqiang
 * @since 2019-03-05
 */
public class YanXuanExceptionInfo implements Serializable {

    private static final long serialVersionUID = -8623485772934764536L;

    private String orderId;

    private String reason;

    private String extData;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getExtData() {
        return extData;
    }

    public void setExtData(String extData) {
        this.extData = extData;
    }
}
