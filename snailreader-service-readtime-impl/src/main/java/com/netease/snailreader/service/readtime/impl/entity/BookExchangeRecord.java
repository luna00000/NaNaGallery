package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class BookExchangeRecord implements Serializable {
    private static final long serialVersionUID = 8154638784006805206L;

    private long id;

    private long userId;

    private long bookId;

    private int exchangeType;

    private int useCoins;

    private int useCostCoins;

    private int originalUseCoins;

    private long createTime;

    private long updateTime;

    private int status;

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

    public long getBookId() {
        return bookId;
    }

    public void setBookId(long bookId) {
        this.bookId = bookId;
    }

    public int getExchangeType() {
        return exchangeType;
    }

    public void setExchangeType(int exchangeType) {
        this.exchangeType = exchangeType;
    }

    public int getUseCoins() {
        return useCoins;
    }

    public void setUseCoins(int useCoins) {
        this.useCoins = useCoins;
    }

    public int getUseCostCoins() {
        return useCostCoins;
    }

    public void setUseCostCoins(int useCostCoins) {
        this.useCostCoins = useCostCoins;
    }

    public int getOriginalUseCoins() {
        return originalUseCoins;
    }

    public void setOriginalUseCoins(int originalUseCoins) {
        this.originalUseCoins = originalUseCoins;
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

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}
