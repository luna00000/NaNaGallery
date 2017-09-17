package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.netease.snailreader.common.util.AES;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.util.VersionUtil;

public class ClientInfo implements Serializable {

    private static final long serialVersionUID = 9111737576506287887L;

    private static final Logger logger = LoggerFactory.getLogger(ClientInfo.class);

    private static final byte[] IV = CommonConfig.Key.DEFAULT_IV;

    private static final byte[] KEY = CommonConfig.Key.DEFAULT_KEY;

    private ClientPlatform clientPlatform = ClientPlatform.UNKNOWN;

    private String clientVersion = "";

    private String protocolVersion = "";

    private String deviceId = "";

    private String deviceName = "";

    private String resolution = "";

    private String osType = "";

    private String osVersion = "";

    private String channelId = "";

    private ClientInfo() {
    }

    public ClientPlatform getClientPlatform() {
        return clientPlatform;
    }

    public String getClientVersion() {
        return clientVersion;
    }

    public String getProtocolVersion() {
        return protocolVersion;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public String getResolution() {
        return resolution;
    }

    public String getOsType() {
        return osType;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public String getChannelId() {
        return channelId;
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

    private static final Pattern pattern = Pattern.compile("([^();]*)\\s+\\((.*)\\)\\s*\\((.*)\\)\\s*\\((.*)\\).*");

    public static ClientInfo parse(String userAgent) {
        ClientInfo result = new ClientInfo();
        if (StringUtils.isBlank(userAgent)) {
            return result;
        }

        userAgent = userAgent.trim();
        Matcher matcher = pattern.matcher(userAgent);
        if (!matcher.matches()) {
            return result;
        }

        try {
            String[] clientParts = StringUtils.split(matcher.group(1), '/');
            result.clientPlatform = ClientPlatform.parse(clientParts[0], ClientPlatform.UNKNOWN);
            result.clientVersion = clientParts[1];
            result.protocolVersion = clientParts[2];

            String[] deviceParts = StringUtils.splitPreserveAllTokens(matcher.group(2), ';');
            result.deviceId = AES.decryptHex(deviceParts[0].toCharArray(), KEY, IV, "UTF-8");
            result.deviceName = deviceParts[1];
            result.resolution = deviceParts[2];

            String[] osParts = StringUtils.split(matcher.group(3), ';');
            result.osType = osParts[0];
            result.osVersion = osParts[1];

            result.channelId = matcher.group(4);
        } catch (Exception e) {
            logger.warn("parse client info error, ua:{}", userAgent, e);
        }
        return result;
    }
}
