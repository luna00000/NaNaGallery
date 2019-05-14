package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.netease.snailreader.service.readtime.api.entity.pay.OutBuyRequest;
import com.netease.snailreader.service.readtime.impl.constant.OutTradeStatus;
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

    private int tradeStatus;

    private String partnerId;

    private long userId;

    private int money;

    // 对于时长类订单且没有对应的goodId时，amount即为对应的天数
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
        trade.setTradeStatus(OutTradeStatus.COMPLETE.getIntValue());
        trade.setPartnerId(partnerId);
        trade.setMoney(readTimeTrade.getMoney());
        trade.setAmount(readTimeTrade.getAmount());
        trade.setGoodId(readTimeTrade.getGoodId());
        trade.setPayTime(readTimeTrade.getPayTime());
        trade.setCreateTime(time);
        return trade;
    }

    public static OutTrade newInstance(OutBuyRequest request, ReadTimeTrade readTimeTrade) {
        long time = System.currentTimeMillis();
        OutTrade trade = new OutTrade();
        trade.setUserId(request.getUserId());
        trade.setTradeNo(readTimeTrade.getTradeNo());
        trade.setOutTradeNo(request.getOutTradeNo());
        trade.setTradeType(request.getTradeType());
        trade.setTradeStatus(request.getTradeStatus());
        trade.setPartnerId(request.getPartnerId());
        trade.setMoney(request.getMoney());
        trade.setAmount(request.getAmount());
        trade.setGoodId(request.getGoodId());
        if (request.getTradeStatus() == OutTradeStatus.COMPLETE.getIntValue()) {
            trade.setPayTime(request.getPayTime());
        } else {
            trade.setPayTime(0L);
        }
        trade.setRelatedId(request.getRelatedId());
        trade.setAttachInfo(request.getAttachInfo());
        trade.setCreateTime(time);
        return trade;
    }
}