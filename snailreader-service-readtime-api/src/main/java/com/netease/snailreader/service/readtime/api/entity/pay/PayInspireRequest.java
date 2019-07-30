package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class PayInspireRequest implements Serializable {
    private static final long serialVersionUID = 7104602441550982836L;

    private long userId;

    private String platform;

    private ReadTimeGood good;

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public ReadTimeGood getGood() {
        return good;
    }

    public void setGood(ReadTimeGood good) {
        this.good = good;
    }
}
