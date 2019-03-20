package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class YanXuanOrderCancelResult implements Serializable {

    private static final long serialVersionUID = -7113430941576422498L;

    private int cancelStatus;

    private String rejectReason;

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
