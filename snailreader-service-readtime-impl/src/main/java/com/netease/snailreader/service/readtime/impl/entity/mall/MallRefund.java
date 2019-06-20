package com.netease.snailreader.service.readtime.impl.entity.mall;

import java.io.Serializable;

import com.netease.snailreader.common.ext.mybatis.annotation.KeyProperty;
import lombok.Data;

@Data
public class MallRefund implements Serializable {

    private static final long serialVersionUID = -6235778215615958779L;

    @KeyProperty
    private long requestId;

    private long userId;

    private long orderId;

    private String packageId;

    private String skuId;

    private int count;

    private int unitMoney;

    private int totalExpFee;

    private int totalMoney;

    private String applyUserName;

    private String applyUserPhone;

    private String refundReason;

    private String refundReasonDesc;

    private String trackingCompany;

    private String trackingNum;

    private int refundStatus;

    private String applyId;

    private int returnType;

    private String returnAddress;

    private String denyReason;

    private long createTime;

    private long updateTime;

    private String refundPicUrls;

    private String platform;

    private String deviceId;

    private String channelId;

    private String ip;
}
