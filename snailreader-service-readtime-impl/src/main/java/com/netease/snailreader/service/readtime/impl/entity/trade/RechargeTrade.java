package com.netease.snailreader.service.readtime.impl.entity.trade;

import java.io.Serializable;

import com.netease.snailreader.service.readtime.api.entity.pay.RechargeGood;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.TradeType;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
import com.netease.snailreader.service.readtime.impl.util.TradeUtil;
import lombok.Getter;
import lombok.Setter;

/**
 * @author baizhichao
 */
@Getter
@Setter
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

    @Override
    public long getUserId() {
        return userId;
    }

    @Override
    public PayMethod getPayMethod() {
        return payMethod;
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
        trade.setRechargeNo(TradeUtil.genTradeNo(userId, time, TradeType.RECHARGE_TRADE));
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
}
