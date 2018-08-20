package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.netease.snailreader.common.util.VersionUtil;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;

public class ClientInfo implements Serializable {

    private static final long serialVersionUID = 9111737576506287887L;

    private ClientPlatform clientPlatform = ClientPlatform.UNKNOWN;

    private String clientVersion = "";

    private String protocolVersion = "";

    private String deviceId = "";

    private String deviceName = "";

    private String resolution = "";

    private String osType = "";

    private String osVersion = "";

    private String channelId = "";

    public ClientPlatform getClientPlatform() {
        return clientPlatform;
    }

    public void setClientPlatform(ClientPlatform clientPlatform) {
        this.clientPlatform = clientPlatform;
    }

    public String getClientVersion() {
        return clientVersion;
    }

    public void setClientVersion(String clientVersion) {
        this.clientVersion = clientVersion;
    }

    public String getProtocolVersion() {
        return protocolVersion;
    }

    public void setProtocolVersion(String protocolVersion) {
        this.protocolVersion = protocolVersion;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    public String getOsType() {
        return osType;
    }

    public void setOsType(String osType) {
        this.osType = osType;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }

    public String getChannelId() {
        return channelId;
    }

    public void setChannelId(String channelId) {
        this.channelId = channelId;
    }

    @JsonIgnore
    public boolean isAndroid() {
        return getClientPlatform() == ClientPlatform.ANDROID;
    }

    @JsonIgnore
    public boolean isIPhone() {
        return getClientPlatform() == ClientPlatform.IPHONE;
    }

    public boolean isClientVersion(String targetVersion) {
        return VersionUtil.isVersion(getClientVersion(), targetVersion);
    }

    public boolean isClientLtVersion(String targetVersion) {
        return VersionUtil.isLtVersion(getClientVersion(), targetVersion);
    }

    public boolean isClientLteVersion(String targetVersion) {
        return VersionUtil.isLteVersion(getClientVersion(), targetVersion);
    }

    public boolean isClientGtVersion(String targetVersion) {
        return VersionUtil.isGtVersion(getClientVersion(), targetVersion);
    }

    public boolean isClientGteVersion(String targetVersion) {
        return VersionUtil.isGteVersion(getClientVersion(), targetVersion);
    }

    public boolean isProtocolVersion(String targetVersion) {
        return VersionUtil.isVersion(getProtocolVersion(), targetVersion);
    }

    public boolean isProtocolLtVersion(String targetVersion) {
        return VersionUtil.isLtVersion(getProtocolVersion(), targetVersion);
    }

    public boolean isProtocolLteVersion(String targetVersion) {
        return VersionUtil.isLteVersion(getProtocolVersion(), targetVersion);
    }

    public boolean isProtocolGtVersion(String targetVersion) {
        return VersionUtil.isGtVersion(getProtocolVersion(), targetVersion);
    }

    public boolean isProtocolGteVersion(String targetVersion) {
        return VersionUtil.isGteVersion(getProtocolVersion(), targetVersion);
    }
}
