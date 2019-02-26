package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class YanXuanRefundRequest implements Serializable {
    private static final long serialVersionUID = -1476740440200010909L;

    private String requestId;

    private String orderId;

    private ApplyUser applyUser;

    private YanXuanApplySku applySku;

    public String getRequestId() {
        return requestId;
    }

    public YanXuanRefundRequest setRequestId(String requestId) {
        this.requestId = requestId;
        return this;
    }

    public String getOrderId() {
        return orderId;
    }

    public YanXuanRefundRequest setOrderId(String orderId) {
        this.orderId = orderId;
        return this;
    }

    public ApplyUser getApplyUser() {
        return applyUser;
    }

    public YanXuanRefundRequest setApplyUser(ApplyUser applyUser) {
        this.applyUser = applyUser;
        return this;
    }

    public YanXuanApplySku getApplySku() {
        return applySku;
    }

    public YanXuanRefundRequest setApplySku(YanXuanApplySku applySku) {
        this.applySku = applySku;
        return this;
    }

    public static class ApplyUser implements Serializable {

        private static final long serialVersionUID = -8474677380905518091L;

        private String name;

        private String mobile;

        public String getName() {
            return name;
        }

        public ApplyUser setName(String name) {
            this.name = name;
            return this;
        }

        public String getMobile() {
            return mobile;
        }

        public ApplyUser setMobile(String mobile) {
            this.mobile = mobile;
            return this;
        }
    }
}
