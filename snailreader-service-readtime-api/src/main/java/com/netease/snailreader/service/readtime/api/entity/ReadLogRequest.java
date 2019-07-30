package com.netease.snailreader.service.readtime.api.entity;

import java.io.Serializable;
import java.util.Map;

/**
 * @author baizhichao
 */
public class ReadLogRequest implements Serializable {
    private static final long serialVersionUID = 7055982987194266482L;

    private long userId;

    private String readLogs;

    private Map<String, Object> clientInfo;

    private String clientIp;

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getReadLogs() {
        return readLogs;
    }

    public void setReadLogs(String readLogs) {
        this.readLogs = readLogs;
    }

    public Map<String, Object> getClientInfo() {
        return clientInfo;
    }

    public void setClientInfo(Map<String, Object> clientInfo) {
        this.clientInfo = clientInfo;
    }

    public String getClientIp() {
        return clientIp;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }
}
