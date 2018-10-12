package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;
import java.security.SecureRandom;
import java.util.Random;

import org.apache.commons.lang3.RandomStringUtils;

import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.api.entity.pay.RechargeGood;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;

/**
 * @author baizhichao
 */
public class RechargeTrade implements Serializable, PayTrade {
    private static final long serialVersionUID = -6697343440286714888L;

    private long rechargeId;

    private String rechargeNo;

    private long userId;

    private int money;

    private TradeStatus tradeStatus;

    private PayMethod payMethod;

    private String platform;

    private String deviceId;

    private String channelId;

    private String ip;

    private long payTime;

    private long createTime;

    private long updateTime;

    private int status;

    private long rechargeGoodId;

    public long getRechargeId() {
        return rechargeId;
    }

    public void setRechargeId(long rechargeId) {
        this.rechargeId = rechargeId;
    }

    public String getRechargeNo() {
        return rechargeNo;
    }

    public void setRechargeNo(String rechargeNo) {
        this.rechargeNo = rechargeNo;
    }

    @Override
    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getMoney() {
        return money;
    }

    public void setMoney(int money) {
        this.money = money;
    }

    public TradeStatus getTradeStatus() {
        return tradeStatus;
    }

    public void setTradeStatus(TradeStatus tradeStatus) {
        this.tradeStatus = tradeStatus;
    }

    @Override
    public PayMethod getPayMethod() {
        return payMethod;
    }

    public void setPayMethod(PayMethod payMethod) {
        this.payMethod = payMethod;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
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

    public long getPayTime() {
        return payTime;
    }

    public void setPayTime(long payTime) {
        this.payTime = payTime;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public long getRechargeGoodId() {
        return rechargeGoodId;
    }

    public void setRechargeGoodId(long rechargeGoodId) {
        this.rechargeGoodId = rechargeGoodId;
    }

    @Override
    public String getPlatformTradeNo() {
        return getRechargeNo();
    }

    @Override
    public long getTradeTime() {
        return getCreateTime();
    }

    @Override
    public int getTradeMoneyInCents() {
        return getMoney();
    }

    @Override
    public String getUserIp() {
        return getIp();
    }

    @Override
    public boolean isWithhold() {
        return false;
    }

    public static RechargeTrade newInstance(long userId, RechargeGood good, PayMethod payMethod, String platform,
                                            String deviceId, String channelId, String ip) {
        long time = System.currentTimeMillis();
        RechargeTrade trade = new RechargeTrade();
        trade.setRechargeNo(genTradeNo(userId, time));
        trade.setUserId(userId);
        trade.setMoney(good.getMoney());
        trade.setTradeStatus(TradeStatus.UNPAID);
        trade.setPayMethod(payMethod);
        trade.setPlatform(platform);
        trade.setDeviceId(deviceId);
        trade.setChannelId(channelId);
        trade.setIp(ip);
        trade.setPayTime(0);
        trade.setCreateTime(time);
        trade.setUpdateTime(time);
        trade.setStatus(0);
        trade.setRechargeGoodId(good.getRechargeGoodId());
        return trade;
    }

    private static final Random random = new SecureRandom();

    public static final String TRADE_NO_PREFIX = "CZ";

    public static String genTradeNo(long userId, long time) {
        StringBuilder builder = new StringBuilder();
        builder.append(TRADE_NO_PREFIX);
        builder.append(DateUtil.formatTime(time, "yyyyMMddHHmmssSSS"));
        builder.append(RandomStringUtils.random(3, 0, 0, false, true, null, random));
        builder.append(String.format("%03d", userId % 1000));
        return builder.toString();
    }
}
