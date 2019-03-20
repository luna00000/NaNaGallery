package com.netease.snailreader.service.readtime.api.exception;

/**
 * @author xuqiang
 * @since 2019-03-15
 */
public class MallResourceNotFoundException extends MallException {

    private static final long serialVersionUID = 4701269011837297052L;

    public MallResourceNotFoundException() {
    }

    public MallResourceNotFoundException(String message) {
        super(message);
    }

    public MallResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public MallResourceNotFoundException(Throwable cause) {
        super(cause);
    }

    public MallResourceNotFoundException(String message, Throwable cause, boolean enableSuppression,
                                         boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
