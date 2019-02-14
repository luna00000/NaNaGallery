package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;
import java.security.SecureRandom;
import java.util.Random;

import org.apache.commons.lang3.RandomStringUtils;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import lombok.Getter;
import lombok.Setter;

/**
 * @author xuqiang
 */
@Getter
@Setter
public class OutTrade implements Serializable {

    private static final long serialVersionUID = 9124653100454585735L;

    @JsonIgnore
    private long id;

    private String tradeNo;

    private String outTradeNo;

    private int tradeType;

    private TradeStatus tradeStatus;

    private String partnerId;

    private long userId;

    private int money;

    private int amount;

    private long goodId;

    private String relatedId;

    private long payTime;

    private long createTime;

    @JsonIgnore
    private long dbUpdateTime;

    private String attachInfo;

    public static OutTrade newInstance(long userId, String outTradeNo, int tradeType, String partnerId, int money,
                                       int amount, long goodId, long payTime) {
        long time = System.currentTimeMillis();
        OutTrade trade = new OutTrade();
        trade.setUserId(userId);
        trade.setTradeNo(genTradeNo(userId, time));
        trade.setOutTradeNo(outTradeNo);
        trade.setTradeType(tradeType);
        trade.setTradeStatus(TradeStatus.PRE_PAID);
        trade.setPartnerId(partnerId);
        trade.setMoney(money);
        trade.setAmount(amount);
        trade.setGoodId(goodId);
        trade.setPayTime(payTime);
        trade.setCreateTime(time);
        return trade;
    }

    private static final Random random = new SecureRandom();

    public static final String TRADE_NO_PREFIX = "OUT";

    public static String genTradeNo(long userId, long time) {
        StringBuilder builder = new StringBuilder();
        builder.append(TRADE_NO_PREFIX);
        builder.append(DateUtil.formatTime(time, "yyyyMMddHHmmssSSS"));
        builder.append(RandomStringUtils.random(3, 0, 0, false, true, null, random));
        builder.append(String.format("%03d", userId % 1000));
        return builder.toString();
    }
}