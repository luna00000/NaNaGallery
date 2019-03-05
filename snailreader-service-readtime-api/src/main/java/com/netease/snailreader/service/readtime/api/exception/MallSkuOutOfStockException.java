package com.netease.snailreader.service.readtime.api.exception;

/**
 * @author xuqiang
 * @since 2019-03-05
 */
public class MallSkuOutOfStockException extends MallException {

    private static final long serialVersionUID = -3812388357079532835L;

    public MallSkuOutOfStockException() {
    }

    public MallSkuOutOfStockException(String message) {
        super(message);
    }

    public MallSkuOutOfStockException(String message, Throwable cause) {
        super(message, cause);
    }

    public MallSkuOutOfStockException(Throwable cause) {
        super(cause);
    }

    public MallSkuOutOfStockException(String message, Throwable cause, boolean enableSuppression,
                                      boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
