package com.netease.snailreader.service.readtime.api.exception;

/**
 * @author xuqiang
 * @since 2019-03-05
 */
public class MallNetworkException extends MallException {

    private static final long serialVersionUID = 8172162245064369210L;

    public MallNetworkException() {
    }

    public MallNetworkException(String message) {
        super(message);
    }

    public MallNetworkException(String message, Throwable cause) {
        super(message, cause);
    }

    public MallNetworkException(Throwable cause) {
        super(cause);
    }

    public MallNetworkException(String message, Throwable cause, boolean enableSuppression,
                                boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
