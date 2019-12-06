package com.netease.snailreader.service.readtime.impl.entity.reward;

import java.io.Serializable;

import com.netease.snailreader.common.ext.mybatis.annotation.KeyProperty;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.reward.CashOutStatus;
import lombok.Data;

@Data
public class UserRewardCashOutTrade implements Serializable {

    private static final long serialVersionUID = -4970620408464025267L;

    @KeyProperty
    private long id;

    private String tradeNo;

    private long userId;

    private int money;

    private TradeStatus tradeStatus;

    private String payMethod;

    private String appId;

    private String openId;

    private String platform;

    private String deviceId;

    private String channelId;

    private String ip;

    private long payTime;

    private String operator;

    private String remark;

    private CashOutStatus status;

    private long createTime;

    private String paymentNo;

    private String nickName;

    private int taxes;

    private int type;

    private String relatedId;

    private String attachInfo;
}
