package com.netease.snailreader.service.readtime.impl.entity.trade;

import java.io.Serializable;

import com.google.common.base.Preconditions;
import com.netease.snailreader.common.ext.mybatis.annotation.KeyProperty;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.entity.pay.PayRequest;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.TradeType;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
import com.netease.snailreader.service.readtime.impl.util.TradeUtil;
import lombok.Getter;
import lombok.Setter;

/**
 * @author xuqiang
 * @since 2019-07-11
 */
@Getter
@Setter
public class CommonTrade implements PayTrade, Serializable {

    private static final long serialVersionUID = 1635265328665411094L;

    @KeyProperty
    private long id;

    private long userId;

    private String tradeNo;

    private String outTradeNo;

    private TradeType tradeType;

    private TradeStatus tradeStatus;

    private long goodId;

    private int amount;

    private int unitMoney;

    private int totalMoney;

    private PayMethod payMethod;

    private long payTime;

    private long createTime;

    private String relatedId;

    private String platform;

    private String deviceId;

    private String channelId;

    private String ip;

    private String attachInfo;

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
        return getTotalMoney();
    }

    @Override
    public String getUserIp() {
        return getIp();
    }

    @Override
    public boolean isWithhold() {
        return false;
    }

    public static CommonTrade newCommonTrade(PayRequest request) {
        TradeType tradeType = TradeType.parse(request.getTradeType());
        Preconditions.checkArgument(tradeType != null, "tradeType required");
        long userId = request.getUserId();
        long time = System.currentTimeMillis();

        CommonTrade trade = new CommonTrade();
        trade.setUserId(request.getUserId());
        trade.setGoodId(request.getGoodId());
        trade.setAmount(request.getAmount());
        trade.setUnitMoney(request.getUnitMoney());
        trade.setTotalMoney(request.getTotalMoney());
        trade.setTradeNo(TradeUtil.genTradeNo(userId, time, tradeType));
        trade.setTradeStatus(TradeStatus.UNPAID);
        trade.setPayMethod(PayMethod.parse(request.getPayMethod()));
        trade.setTradeType(tradeType);
        trade.setRelatedId(request.getRelatedId());
        trade.setCreateTime(time);
        trade.setAttachInfo(request.getAttachMap() != null ? JacksonUtil.toString(request.getAttachMap()) : null);
        trade.setChannelId(request.getChannelId());
        trade.setPlatform(request.getClientPlatform());
        trade.setDeviceId(request.getDeviceId());
        trade.setIp(request.getIp());
        return trade;
    }
}
