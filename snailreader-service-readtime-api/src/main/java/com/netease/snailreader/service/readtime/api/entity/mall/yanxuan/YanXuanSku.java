package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;
import java.math.BigDecimal;

import com.netease.snailreader.service.readtime.api.util.Util;

/**
 * @author baizhichao
 */
public class YanXuanSku implements Serializable {
    private static final long serialVersionUID = 6645062036804846521L;

    private String id;

    //渠道售价，格式：50.00
    private BigDecimal channelPrice;

    private String picUrl;

    private String displayString;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public BigDecimal getChannelPrice() {
        return channelPrice;
    }

    public int getChannelPriceInCents() {
        return Util.yuanToCents(getChannelPrice());
    }

    public void setChannelPrice(BigDecimal channelPrice) {
        this.channelPrice = channelPrice;
    }

    public String getPicUrl() {
        return picUrl;
    }

    public void setPicUrl(String picUrl) {
        this.picUrl = picUrl;
    }

    public String getDisplayString() {
        return displayString;
    }

    public void setDisplayString(String displayString) {
        this.displayString = displayString;
    }
}
