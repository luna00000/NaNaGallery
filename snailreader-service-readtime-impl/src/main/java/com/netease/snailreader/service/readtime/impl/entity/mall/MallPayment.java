package com.netease.snailreader.service.readtime.impl.entity.mall;

import java.io.Serializable;

import com.netease.snailreader.common.component.pay.notify.AbstractPayNotify;
import com.netease.snailreader.common.ext.mybatis.annotation.KeyProperty;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayPlatformSource;
import lombok.Getter;
import lombok.Setter;

/**
 * @author xuqiang
 * @since 2019-02-28
 */
@Getter
@Setter
public class MallPayment implements Serializable {

    private static final long serialVersionUID = 6310855273000163600L;

    @KeyProperty
    private long id;

    private long userId;

    private long orderId;

    private String transactionId;

    private PayPlatform payPlatform;

    private int money;

    private long createTime;

    private long updateTime;

    private String detailInfo;

    private String remark;

    private String uni;

    public static MallPayment newInstance(MallOrder mallOrder, AbstractPayNotify notify) {
        MallPayment payment = new MallPayment();
        payment.setUserId(mallOrder.getUserId());
        payment.setOrderId(mallOrder.getOrderId());
        payment.setTransactionId(notify.getTransactionId());

        if (!(notify instanceof PayPlatformSource)) {
            throw new IllegalArgumentException("notify should implement PayPlatformSource");
        }
        payment.setPayPlatform(((PayPlatformSource) notify).getPayPlatform());

        payment.setMoney(notify.getMoneyInCents());
        long time = System.currentTimeMillis();
        payment.setCreateTime(time);
        payment.setUpdateTime(time);
        payment.setDetailInfo(notify.toJsonString());
        return payment;
    }
}
