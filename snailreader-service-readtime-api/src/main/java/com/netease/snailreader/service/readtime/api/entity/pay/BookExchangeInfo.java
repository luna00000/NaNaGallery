package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class BookExchangeInfo implements Serializable {
    private static final long serialVersionUID = -1518270012638598266L;

    private long bookId;

    private int originalUseCoins;

    private int finalUseCoins;

    public BookExchangeInfo() {
    }

    public BookExchangeInfo(long bookId, int originalUseCoins, int finalUseCoins) {
        this.bookId = bookId;
        this.originalUseCoins = originalUseCoins;
        this.finalUseCoins = finalUseCoins;
    }

    public long getBookId() {
        return bookId;
    }

    public void setBookId(long bookId) {
        this.bookId = bookId;
    }

    public int getOriginalUseCoins() {
        return originalUseCoins;
    }

    public void setOriginalUseCoins(int originalUseCoins) {
        this.originalUseCoins = originalUseCoins;
    }

    public int getFinalUseCoins() {
        return finalUseCoins;
    }

    public void setFinalUseCoins(int finalUseCoins) {
        this.finalUseCoins = finalUseCoins;
    }
}
