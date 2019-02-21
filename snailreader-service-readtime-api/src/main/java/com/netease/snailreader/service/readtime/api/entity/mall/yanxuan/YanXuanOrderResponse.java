package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;
import java.util.List;

/**
 * @author baizhichao
 */
public class YanXuanOrderResponse implements Serializable {
    private static final long serialVersionUID = -3800424380827325297L;

    private String orderId;

    private String orderStatus;

    private List<YanXuanOrderPackage> orderPackages;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public List<YanXuanOrderPackage> getOrderPackages() {
        return orderPackages;
    }

    public void setOrderPackages(List<YanXuanOrderPackage> orderPackages) {
        this.orderPackages = orderPackages;
    }
}
