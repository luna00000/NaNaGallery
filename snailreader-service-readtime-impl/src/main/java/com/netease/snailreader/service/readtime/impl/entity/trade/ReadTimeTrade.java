package com.netease.snailreader.service.readtime.impl.entity.trade;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.netease.snailreader.service.readtime.api.entity.pay.OutBuyRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.TradeType;
import com.netease.snailreader.service.readtime.impl.entity.OutTrade;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
import com.netease.snailreader.service.readtime.impl.util.TradeUtil;
import lombok.Getter;
import lombok.Setter;

/**
 * @author baizhichao
 */
@Getter
@Setter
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

    @Override
    public long getUserId() {
        return userId;
    }

    @Override
    public PayMethod getPayMethod() {
        return payMethod;
    }

    @Override
    public boolean isWithhold() {
        return withhold;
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
        trade.setTradeNo(TradeUtil.genTradeNo(userId, time, TradeType.READ_TIME_TRADE));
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
        trade.setTradeNo(TradeUtil.genTradeNo(userId, time, TradeType.READ_TIME_TRADE));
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

    public static ReadTimeTrade newPaidInstance(OutBuyRequest request, PayMethod payMethod, String platform,
                                                String deviceId) {
        long time = System.currentTimeMillis();
        ReadTimeTrade trade = new ReadTimeTrade();
        long userId = request.getUserId();
        trade.setTradeNo(TradeUtil.genTradeNo(userId, time, TradeType.READ_TIME_TRADE));
        trade.setUserId(userId);
        trade.setDays(request.getDays());
        trade.setMoney(request.getMoney());
        trade.setAmount(request.getAmount());
        trade.setTradeStatus(TradeStatus.PAID);
        trade.setPayMethod(payMethod);
        trade.setPlatform(platform);
        trade.setDeviceId(deviceId);
        trade.setPayTime(request.getPayTime());
        trade.setCreateTime(time);
        trade.setUpdateTime(time);
        trade.setStatus(0);
        trade.setGoodId(request.getGoodId());
        trade.setWithhold(false);
        return trade;
    }

    public static ReadTimeTrade newPaidInstance(OutTrade outTrade, PayMethod payMethod, String platform) {
        long time = System.currentTimeMillis();
        ReadTimeTrade trade = new ReadTimeTrade();
        trade.setTradeNo(outTrade.getTradeNo());
        trade.setUserId(outTrade.getUserId());
        trade.setDays(outTrade.getAmount());
        trade.setMoney(outTrade.getMoney());
        trade.setAmount(outTrade.getAmount());
        trade.setTradeStatus(TradeStatus.PAID);
        trade.setPayMethod(payMethod);
        trade.setPlatform(platform);
        trade.setDeviceId(null);
        trade.setPayTime(outTrade.getPayTime());
        trade.setCreateTime(time);
        trade.setUpdateTime(time);
        trade.setStatus(0);
        trade.setGoodId(outTrade.getGoodId());
        trade.setWithhold(false);
        return trade;
    }
}
