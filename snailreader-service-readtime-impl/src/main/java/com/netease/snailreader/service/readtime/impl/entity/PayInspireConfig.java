package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

import org.apache.commons.lang.math.RandomUtils;

/**
 * @author baizhichao
 */
public class PayInspireConfig implements Serializable {
    private static final long serialVersionUID = -6243750784550805246L;

    private int days;

    private int minCoins;

    private int maxCoins;

    public PayInspireConfig() {
    }

    public PayInspireConfig(int days, int minCoins, int maxCoins) {
        this.days = days;
        this.minCoins = minCoins;
        this.maxCoins = maxCoins;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public int getMinCoins() {
        return minCoins;
    }

    public void setMinCoins(int minCoins) {
        this.minCoins = minCoins;
    }

    public int getMaxCoins() {
        return maxCoins;
    }

    public void setMaxCoins(int maxCoins) {
        this.maxCoins = maxCoins;
    }

    public int randomCoins() {
        return (RandomUtils.nextInt(getMaxCoins() / 100 - getMinCoins() / 100) + getMinCoins() / 100) * 100;
    }
}
