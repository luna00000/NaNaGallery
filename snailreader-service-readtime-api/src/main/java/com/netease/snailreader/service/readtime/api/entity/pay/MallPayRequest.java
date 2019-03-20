package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;
import java.util.Map;

/**
 * @author xuqiang
 * @since 2019-02-28
 */
public class MallPayRequest implements Serializable {

    private static final long serialVersionUID = -1089356146677226842L;

    private long userId;

    private String orderNo;

    private long orderId;

    private int moneyInCents;

    private String payMethod;

    private String clientPlatform;

    private String deviceId;

    private String userIp;

    private String notifyUrl;

    Map<String, String> extraMap;

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public long getOrderId() {
        return orderId;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }

    public int getMoneyInCents() {
        return moneyInCents;
    }

    public void setMoneyInCents(int moneyInCents) {
        this.moneyInCents = moneyInCents;
    }

    public String getPayMethod() {
        return payMethod;
    }

    public void setPayMethod(String payMethod) {
        this.payMethod = payMethod;
    }

    public String getClientPlatform() {
        return clientPlatform;
    }

    public void setClientPlatform(String clientPlatform) {
        this.clientPlatform = clientPlatform;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getUserIp() {
        return userIp;
    }

    public void setUserIp(String userIp) {
        this.userIp = userIp;
    }

    public String getNotifyUrl() {
        return notifyUrl;
    }

    public void setNotifyUrl(String notifyUrl) {
        this.notifyUrl = notifyUrl;
    }

    public Map<String, String> getExtraMap() {
        return extraMap;
    }

    public void setExtraMap(Map<String, String> extraMap) {
        this.extraMap = extraMap;
    }
}
