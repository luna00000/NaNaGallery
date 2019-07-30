package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class AppleIapCallbackRequest implements Serializable {
    private static final long serialVersionUID = 9082560999829103734L;

    /**
     * iap凭证
     */
    private String receipt;

    /**
     * 提交验证的用户id
     */
    private long userId;

    /**
     * 提交验证的客户端平台
     */
    private String clientPlatform;

    /**
     * 提交验证客户端设备id
     */
    private String deviceId;

    /**
     * 发送的客户端渠道id
     */
    private String channelId;

    /**
     * 提交验证的客户端ip
     */
    private String ip;

    /**
     * 支付激励token信息
     */
    private String giftToken;

    public String getReceipt() {
        return receipt;
    }

    public void setReceipt(String receipt) {
        this.receipt = receipt;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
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

    public String getGiftToken() {
        return giftToken;
    }

    public void setGiftToken(String giftToken) {
        this.giftToken = giftToken;
    }
}
