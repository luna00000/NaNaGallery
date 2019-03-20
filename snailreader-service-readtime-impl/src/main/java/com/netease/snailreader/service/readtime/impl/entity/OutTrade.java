package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.entity.trade.ReadTimeTrade;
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

    public static OutTrade newPaidInstance(ReadTimeTrade readTimeTrade, String partnerId, String outTradeNo) {
        long time = System.currentTimeMillis();
        OutTrade trade = new OutTrade();
        trade.setUserId(readTimeTrade.getUserId());
        trade.setTradeNo(readTimeTrade.getTradeNo());
        trade.setOutTradeNo(outTradeNo);
        trade.setTradeType(1);
        trade.setTradeStatus(TradeStatus.PAID);
        trade.setPartnerId(partnerId);
        trade.setMoney(readTimeTrade.getMoney());
        trade.setAmount(readTimeTrade.getAmount());
        trade.setGoodId(readTimeTrade.getGoodId());
        trade.setPayTime(readTimeTrade.getPayTime());
        trade.setCreateTime(time);
        return trade;
    }
}