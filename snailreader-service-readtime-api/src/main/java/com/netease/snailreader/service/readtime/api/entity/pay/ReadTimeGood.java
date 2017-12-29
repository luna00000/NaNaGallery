package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * @author baizhichao
 */
public class ReadTimeGood implements Serializable {
    private static final long serialVersionUID = -3488461087578747237L;

    private long goodId;

    private String itunesId;

    private String title;

    private String imageUrl;

    /**
     * 标记url，一般用于活动强调突出
     */
    private String markImageUrl;

    private int days;

    private int money;

    @JsonIgnore
    private int status;

    public long getGoodId() {
        return goodId;
    }

    public void setGoodId(long goodId) {
        this.goodId = goodId;
    }

    public String getItunesId() {
        return itunesId;
    }

    public void setItunesId(String itunesId) {
        this.itunesId = itunesId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getMarkImageUrl() {
        return markImageUrl;
    }

    public void setMarkImageUrl(String markImageUrl) {
        this.markImageUrl = markImageUrl;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public int getMoney() {
        return money;
    }

    public void setMoney(int money) {
        this.money = money;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    @JsonIgnore
    public boolean isAvailable() {
        return getStatus() == 0;
    }

    public boolean isAutoRenewable() {
        return getItunesId() != null && getItunesId().contains("_renewable");
    }
}
