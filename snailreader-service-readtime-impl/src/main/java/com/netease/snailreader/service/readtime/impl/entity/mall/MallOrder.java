package com.netease.snailreader.service.readtime.impl.entity.mall;

import java.io.Serializable;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.netease.snailreader.common.ext.mybatis.annotation.KeyProperty;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderRequest;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.entity.trade.TradeType;
import com.netease.snailreader.service.readtime.impl.util.TradeUtil;
import lombok.Getter;
import lombok.Setter;

/**
 * @author xuqiang
 * @since 2019-02-25
 */
@Getter
@Setter
public class MallOrder implements Serializable {

    private static final long serialVersionUID = 2186197828922605737L;

    @KeyProperty
    private long orderId;

    private String orderNo;

    private long userId;

    private int orderMoney;

    private int expFee;

    private TradeStatus tradeStatus;

    private PayMethod payMethod;

    private long payExpireTime;

    private long payTime;

    private String receiverInfo;

    private int status;

    private long createTime;

    private long updateTime;

    private String payNo;

    private String cancelReason;

    private long confirmTime;

    private long deliveredTime;

    private String platform;

    private String deviceId;

    private String channelId;

    private String ip;

    // 获取订单状态时最好每次都调用此方法，不要用临时变量缓存，避免订单状态不统一
    public TradeStatus getTradeStatus() {
        if (this.tradeStatus == TradeStatus.UNPAID && this.payExpireTime <= System.currentTimeMillis()) {
            this.tradeStatus = TradeStatus.CLOSE;
        }
        return tradeStatus;
    }

    @JsonIgnore
    public boolean isPaid() {
        return payMethod != null && StringUtils.isNotEmpty(payNo) && payTime > 0;
    }

    @JsonIgnore
    public String getOrderIdInString() {
        return String.valueOf(getOrderId());
    }

    public static MallOrder newInstance(long userId, int orderMoney, int expFee, String receiverInfo, String platform,
                                        String deviceId, String channelId, String ip) {
        MallOrder mallOrder = new MallOrder();
        long time = System.currentTimeMillis();
        mallOrder.setOrderNo(TradeUtil.genTradeNo(userId, time, TradeType.MALL_TRADE));
        mallOrder.setUserId(userId);
        mallOrder.setOrderMoney(orderMoney);
        mallOrder.setExpFee(expFee);
        mallOrder.setReceiverInfo(receiverInfo);
        mallOrder.setTradeStatus(TradeStatus.CREATE);
        mallOrder.setPayExpireTime(time + CommonConfig.Mall.PAY_EXPIRE_INTERVAL);
        mallOrder.setPlatform(platform);
        mallOrder.setDeviceId(deviceId);
        mallOrder.setChannelId(channelId);
        mallOrder.setIp(ip);
        mallOrder.setCreateTime(time);
        mallOrder.setUpdateTime(time);
        return mallOrder;
    }

    public static MallOrder newInstance(MallOrderRequest request) {
        return newInstance(request.getUserId(), request.getOrderMoney(), request.getExpFee(), request.getReceiverInfo(),
                           request.getPlatform(), request.getDeviceId(), request.getChannelId(), request.getIp());
    }
}
