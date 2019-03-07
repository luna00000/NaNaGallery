package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

import com.netease.snailreader.common.ext.mybatis.annotation.KeyProperty;
import com.netease.snailreader.service.readtime.api.entity.pay.RefundRequest;
import com.netease.snailreader.service.readtime.impl.constant.RefundStatus;
import com.netease.snailreader.service.readtime.impl.entity.trade.TradeType;
import com.netease.snailreader.service.readtime.impl.util.TradeUtil;
import lombok.Getter;
import lombok.Setter;

/**
 * @author xuqiang
 * @since 2019-03-07
 */
@Getter
@Setter
public class RefundTrade implements Serializable {

    private static final long serialVersionUID = 5926001395819011149L;

    @KeyProperty
    private long id;

    private long userId;

    private String refundNo;

    private String tradeNo;

    private String transactionId;

    private String payPlatform;

    private int money;

    private String refundReason;

    private RefundStatus refundStatus;

    private long refundTime;

    private int refundType;

    private String relatedId;

    private String attachInfo;

    private long createTime;

    public static RefundTrade newInstance(RefundRequest request, String payPlatform) {
        RefundTrade trade = new RefundTrade();
        long time = System.currentTimeMillis();
        trade.setUserId(request.getUserId());
        trade.setTradeNo(request.getTradeNo());
        trade.setRefundNo(TradeUtil.genTradeNo(request.getUserId(), time, TradeType.REFUND_TRADE));
        trade.setTransactionId("");
        trade.setPayPlatform(payPlatform);
        trade.setMoney(request.getMoney());
        trade.setRefundReason(request.getReason());
        trade.setRefundType(request.getType());
        trade.setRefundStatus(RefundStatus.CREATE);
        trade.setRefundTime(0);
        trade.setRelatedId(request.getRelatedId());
        trade.setAttachInfo(request.getAttachInfo());
        trade.setCreateTime(time);
        return trade;
    }
}
