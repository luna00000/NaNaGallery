package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

import org.apache.commons.lang3.StringUtils;

import com.netease.snailreader.common.component.pay.notify.AbstractPayNotify;
import com.netease.snailreader.common.util.StringUtil;
import com.netease.snailreader.service.readtime.impl.business.service.ItunesService;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.entity.trade.RechargeTrade;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayPlatformSource;

/**
 * @author baizhichao
 */
public class RechargePayment implements Serializable {
    private static final long serialVersionUID = -6453305532563289920L;

    public static final String IAP_FINISH = "finish";

    public static final String IAP_SANDBOX = "sandbox";

    private long id;

    private long userId;

    private long rechargeId;

    private String transactionId;

    private PayPlatform payPlatform;

    private int money;

    private long createTime;

    private long updateTime;

    private String detailInfo;

    private String remark;

    private String uni;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getRechargeId() {
        return rechargeId;
    }

    public void setRechargeId(long rechargeId) {
        this.rechargeId = rechargeId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public PayPlatform getPayPlatform() {
        return payPlatform;
    }

    public void setPayPlatform(PayPlatform payPlatform) {
        this.payPlatform = payPlatform;
    }

    public int getMoney() {
        return money;
    }

    public void setMoney(int money) {
        this.money = money;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }

    public String getDetailInfo() {
        return detailInfo;
    }

    public void setDetailInfo(String detailInfo) {
        this.detailInfo = detailInfo;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getUni() {
        return uni;
    }

    public void setUni(String uni) {
        this.uni = uni;
    }

    public boolean isFinish() {
        return getPayPlatform() != PayPlatform.APPLE ||
               (getRemark() != null && StringUtil.in(IAP_FINISH, StringUtils.split(getRemark(), "|")));
    }

    public boolean isSandBox() {
        return getPayPlatform() == PayPlatform.APPLE &&
               (getRemark() != null && StringUtil.in(IAP_SANDBOX, StringUtils.split(getRemark(), "|")));
    }

    public static RechargePayment newInstance(RechargeTrade trade, AbstractPayNotify notify) {
        RechargePayment payment = new RechargePayment();
        payment.setUserId(trade.getUserId());
        payment.setRechargeId(trade.getRechargeId());
        payment.setTransactionId(notify.getTransactionId());

        if (!(notify instanceof PayPlatformSource)) {
            throw new IllegalArgumentException("notify should implement PayPlatformSource");
        }
        payment.setPayPlatform(((PayPlatformSource) notify).getPayPlatform());

        payment.setMoney(trade.getMoney());
        long time = System.currentTimeMillis();
        payment.setCreateTime(time);
        payment.setUpdateTime(time);
        payment.setDetailInfo(notify.toJsonString());
        return payment;
    }

    public static RechargePayment newInstance(RechargeTrade trade, ItunesService.PurchaseInfo purchaseInfo) {
        RechargePayment payment = new RechargePayment();
        payment.setUserId(trade.getUserId());
        payment.setRechargeId(trade.getRechargeId());
        payment.setTransactionId(purchaseInfo.getTransactionId());
        payment.setPayPlatform(PayPlatform.APPLE);
        payment.setMoney(trade.getMoney());
        long time = System.currentTimeMillis();
        payment.setCreateTime(time);
        payment.setUpdateTime(time);
        payment.setDetailInfo(purchaseInfo.toJsonString());
        if (purchaseInfo.isSandbox()) {
            payment.setRemark(IAP_SANDBOX);
        }
        payment.setUni(purchaseInfo.getUni());
        return payment;
    }
}
