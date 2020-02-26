package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;
import java.util.Map;

/**
 * @author xuqiang
 * @since 2019-07-11
 */
public class PayRequest implements Serializable {

    private static final long serialVersionUID = 6881804016865227756L;

    private long userId;

    private long goodId;

    private String payMethod;

    private String tradeType;

    private int amount = 1;

    private int unitMoney;

    private int totalMoney;

    private String relatedId;

    private String notifyUrl;

    private String clientPlatform;

    private String deviceId;

    private String channelId;

    private String ip;

    private Map<String, String> extraMap;

    private Map<String, Object> attachMap;

    public long getUserId() {
        return userId;
    }

    public PayRequest setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    public long getGoodId() {
        return goodId;
    }

    public PayRequest setGoodId(long goodId) {
        this.goodId = goodId;
        return this;
    }

    public String getPayMethod() {
        return payMethod;
    }

    public PayRequest setPayMethod(String payMethod) {
        this.payMethod = payMethod;
        return this;
    }

    public String getTradeType() {
        return tradeType;
    }

    public PayRequest setTradeType(String tradeType) {
        this.tradeType = tradeType;
        return this;
    }

    public int getAmount() {
        return amount;
    }

    public PayRequest setAmount(int amount) {
        this.amount = amount;
        return this;
    }

    public int getUnitMoney() {
        return unitMoney;
    }

    public PayRequest setUnitMoney(int unitMoney) {
        this.unitMoney = unitMoney;
        return this;
    }

    public int getTotalMoney() {
        return totalMoney;
    }

    public PayRequest setTotalMoney(int totalMoney) {
        this.totalMoney = totalMoney;
        return this;
    }

    public String getNotifyUrl() {
        return notifyUrl;
    }

    public PayRequest setNotifyUrl(String notifyUrl) {
        this.notifyUrl = notifyUrl;
        return this;
    }

    public String getClientPlatform() {
        return clientPlatform;
    }

    public PayRequest setClientPlatform(String clientPlatform) {
        this.clientPlatform = clientPlatform;
        return this;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public PayRequest setDeviceId(String deviceId) {
        this.deviceId = deviceId;
        return this;
    }

    public String getChannelId() {
        return channelId;
    }

    public PayRequest setChannelId(String channelId) {
        this.channelId = channelId;
        return this;
    }

    public String getIp() {
        return ip;
    }

    public PayRequest setIp(String ip) {
        this.ip = ip;
        return this;
    }

    public String getRelatedId() {
        return relatedId;
    }

    public PayRequest setRelatedId(String relatedId) {
        this.relatedId = relatedId;
        return this;
    }

    public Map<String, String> getExtraMap() {
        return extraMap;
    }

    public PayRequest setExtraMap(Map<String, String> extraMap) {
        this.extraMap = extraMap;
        return this;
    }

    public Map<String, Object> getAttachMap() {
        return attachMap;
    }

    public PayRequest setAttachMap(Map<String, Object> attachMap) {
        this.attachMap = attachMap;
        return this;
    }
}
