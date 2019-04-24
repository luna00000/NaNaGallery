package com.netease.snailreader.service.readtime.api.entity.mall;

import java.io.Serializable;
import java.util.List;

/**
 * @author xuqiang
 * @since 2019-02-25
 */
public class MallOrderRequest implements Serializable {

    private static final long serialVersionUID = -2125419442326062073L;

    private List<MallOrderSkuDetail> skuDetails;

    private long userId;

    private int orderMoney;

    private int expFee;

    private String receiverName;

    private String receiverPhone;

    private String receiverProvinceName;

    private String receiverCityName;

    private String receiverDistrictName;

    private String receiverTownName;

    private String receiverAddressDetail;

    private String receiverInfo;

    private String platform;

    private String deviceId;

    private String channelId;

    private String ip;

    public List<MallOrderSkuDetail> getSkuDetails() {
        return skuDetails;
    }

    public void setSkuDetails(List<MallOrderSkuDetail> skuDetails) {
        this.skuDetails = skuDetails;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getOrderMoney() {
        return orderMoney;
    }

    public void setOrderMoney(int orderMoney) {
        this.orderMoney = orderMoney;
    }

    public int getExpFee() {
        return expFee;
    }

    public void setExpFee(int expFee) {
        this.expFee = expFee;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    public String getReceiverProvinceName() {
        return receiverProvinceName;
    }

    public void setReceiverProvinceName(String receiverProvinceName) {
        this.receiverProvinceName = receiverProvinceName;
    }

    public String getReceiverCityName() {
        return receiverCityName;
    }

    public void setReceiverCityName(String receiverCityName) {
        this.receiverCityName = receiverCityName;
    }

    public String getReceiverDistrictName() {
        return receiverDistrictName;
    }

    public void setReceiverDistrictName(String receiverDistrictName) {
        this.receiverDistrictName = receiverDistrictName;
    }

    public String getReceiverTownName() {
        return receiverTownName;
    }

    public void setReceiverTownName(String receiverTownName) {
        this.receiverTownName = receiverTownName;
    }

    public String getReceiverAddressDetail() {
        return receiverAddressDetail;
    }

    public void setReceiverAddressDetail(String receiverAddressDetail) {
        this.receiverAddressDetail = receiverAddressDetail;
    }

    public String getReceiverInfo() {
        return receiverInfo;
    }

    public void setReceiverInfo(String receiverInfo) {
        this.receiverInfo = receiverInfo;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getChannelId() {
        return channelId;
    }

    public void setChannelId(String channelId) {
        this.channelId = channelId;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }
}
