package com.netease.snailreader.service.readtime.impl.entity.withhold;

import java.io.Serializable;

import com.netease.snailreader.service.readtime.impl.constant.PayContract;

/**
 * @author xuqiang
 */
public class UserWithholdGood implements Serializable {

    private static final long serialVersionUID = 2667598015226122582L;

    private long id;

    private long contractId;

    private long userId;

    private long goodId;

    private int status;

    private int days;

    private long nextWithholdTime;

    private long createTime;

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

    public long getGoodId() {
        return goodId;
    }

    public void setGoodId(long goodId) {
        this.goodId = goodId;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getContractId() {
        return contractId;
    }

    public void setContractId(long contractId) {
        this.contractId = contractId;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public long getNextWithholdTime() {
        return nextWithholdTime;
    }

    public void setNextWithholdTime(long nextWithholdTime) {
        this.nextWithholdTime = nextWithholdTime;
    }

    public static UserWithholdGood newInstance(long contractId, long userId, long goodId, int days) {
        UserWithholdGood good = new UserWithholdGood();
        good.setContractId(contractId);
        good.setGoodId(goodId);
        good.setUserId(userId);
        good.setDays(days);
        good.setStatus(PayContract.GoodStatus.CREATE.getIntValue());
        good.setCreateTime(System.currentTimeMillis());
        good.setNextWithholdTime(0L);
        return good;
    }
}
