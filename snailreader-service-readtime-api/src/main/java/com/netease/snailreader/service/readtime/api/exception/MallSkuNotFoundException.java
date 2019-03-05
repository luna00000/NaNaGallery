package com.netease.snailreader.service.readtime.api.exception;

/**
 * @author xuqiang
 * @since 2019-03-05
 */
public class MallSkuNotFoundException extends MallException {

    private static final long serialVersionUID = -3119436120305105892L;

    public MallSkuNotFoundException() {
    }

    public MallSkuNotFoundException(String message) {
        super(message);
    }

    public MallSkuNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public MallSkuNotFoundException(Throwable cause) {
        super(cause);
    }

    public MallSkuNotFoundException(String message, Throwable cause, boolean enableSuppression,
                                    boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
