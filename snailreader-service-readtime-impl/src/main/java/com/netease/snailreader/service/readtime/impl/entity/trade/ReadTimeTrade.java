package com.netease.snailreader.service.readtime.impl.entity.trade;

import java.io.Serializable;
import java.security.SecureRandom;
import java.util.Random;

import org.apache.commons.lang3.RandomStringUtils;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;

/**
 * @author baizhichao
 */
public class ReadTimeTrade implements Serializable, PayTrade {
    private static final long serialVersionUID = -9031713835923136975L;

    @JsonIgnore
    private long tradeId;

    private String tradeNo;

    @JsonIgnore
    private long userId;

    private int days;

    private int money;

    @JsonIgnore
    private TradeStatus tradeStatus;

    @JsonIgnore
    private PayMethod payMethod;

    @JsonIgnore
    private String platform;

    @JsonIgnore
    private String deviceId;

    @JsonIgnore
    private String channelId;

    @JsonIgnore
    private String ip;

    @JsonIgnore
    private long payTime;

    private long createTime;

    @JsonIgnore
    private long updateTime;

    @JsonIgnore
    private int status;

    @JsonIgnore
    private long goodId;

    @JsonIgnore
    private boolean withhold;

    @JsonIgnore
    private String relatedId;

    private int amount;

    public long getTradeId() {
        return tradeId;
    }

    public void setTradeId(long tradeId) {
        this.tradeId = tradeId;
    }

    public String getTradeNo() {
        return tradeNo;
    }

    public void setTradeNo(String tradeNo) {
        this.tradeNo = tradeNo;
    }

    @Override
    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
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

    public long getGoodId() {
        return goodId;
    }

    public void setGoodId(long goodId) {
        this.goodId = goodId;
    }

    @Override
    public boolean isWithhold() {
        return withhold;
    }

    public void setWithhold(boolean withhold) {
        this.withhold = withhold;
    }

    public String getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(String relatedId) {
        this.relatedId = relatedId;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    @Override
    public String getPlatformTradeNo() {
        return getTradeNo();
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

    public static ReadTimeTrade newInstance(long userId, ReadTimeGood good, PayMethod payMethod, String platform,
                                            String deviceId, String channelId, String ip) {
        long time = System.currentTimeMillis();
        ReadTimeTrade trade = new ReadTimeTrade();
        trade.setTradeNo(genTradeNo(userId, time));
        trade.setUserId(userId);
        trade.setDays(good.getDays());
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
        trade.setGoodId(good.getGoodId());
        trade.setWithhold(false);
        trade.setAmount(1);
        return trade;
    }

    public static ReadTimeTrade newPaidInstance(long userId, long goodId, int amount, int days, int money, long payTime,
                                                PayMethod payMethod, String platform, String deviceId) {
        long time = System.currentTimeMillis();
        ReadTimeTrade trade = new ReadTimeTrade();
        trade.setTradeNo(genTradeNo(userId, time));
        trade.setUserId(userId);
        trade.setDays(days);
        trade.setMoney(money);
        trade.setAmount(amount);
        trade.setTradeStatus(TradeStatus.PAID);
        trade.setPayMethod(payMethod);
        trade.setPlatform(platform);
        trade.setDeviceId(deviceId);
        trade.setPayTime(payTime);
        trade.setCreateTime(time);
        trade.setUpdateTime(time);
        trade.setStatus(0);
        trade.setGoodId(goodId);
        trade.setWithhold(false);
        return trade;
    }

    private static final Random random = new SecureRandom();

    public static final String TRADE_NO_PREFIX = "WN";

    public static String genTradeNo(long userId, long time) {
        StringBuilder builder = new StringBuilder();
        builder.append(TRADE_NO_PREFIX);
        builder.append(DateUtil.formatTime(time, "yyyyMMddHHmmssSSS"));
        builder.append(RandomStringUtils.random(3, 0, 0, false, true, null, random));
        builder.append(String.format("%03d", userId % 1000));
        return builder.toString();
    }
}
