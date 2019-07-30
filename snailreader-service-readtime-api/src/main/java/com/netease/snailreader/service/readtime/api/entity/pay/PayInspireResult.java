package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class PayInspireResult implements Serializable {
    private static final long serialVersionUID = 8864288384002734956L;

    private String token;

    private long goodId;

    private int coins;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public long getGoodId() {
        return goodId;
    }

    public void setGoodId(long goodId) {
        this.goodId = goodId;
    }

    public int getCoins() {
        return coins;
    }

    public void setCoins(int coins) {
        this.coins = coins;
    }
}
