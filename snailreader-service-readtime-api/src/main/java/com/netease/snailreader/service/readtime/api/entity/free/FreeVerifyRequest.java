package com.netease.snailreader.service.readtime.api.entity.free;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class FreeVerifyRequest implements Serializable {
    private static final long serialVersionUID = -3068658705151991138L;

    private String location;

    private String clientIp;

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getClientIp() {
        return clientIp;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }
}
