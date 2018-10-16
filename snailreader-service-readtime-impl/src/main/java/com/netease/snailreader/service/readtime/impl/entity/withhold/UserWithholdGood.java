package com.netease.snailreader.service.readtime.impl.entity.withhold;

import java.io.Serializable;

import com.netease.snailreader.service.readtime.impl.constant.PayContract;

/**
 * @author xuqiang
 */
public class UserWithholdGood implements Serializable {

    private static final long serialVersionUID = 2667598015226122582L;

    private long id;

    private long userId;

    private long goodId;

    private int status;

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

    public static UserWithholdGood newInstance(long id, long userId, long goodId) {
        UserWithholdGood good = new UserWithholdGood();
        good.setId(id);
        good.setGoodId(goodId);
        good.setUserId(userId);
        good.setStatus(PayContract.GoodStatus.CREATE.getIntValue());
        good.setCreateTime(System.currentTimeMillis());
        return good;
    }
}
