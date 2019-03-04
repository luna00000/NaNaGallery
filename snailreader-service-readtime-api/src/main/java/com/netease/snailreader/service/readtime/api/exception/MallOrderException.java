package com.netease.snailreader.service.readtime.api.exception;

/**
 * @author xuqiang
 * @since 2019-02-27
 */
public class MallOrderException extends RuntimeException {

    private static final long serialVersionUID = 2464851131822251243L;

    private int code;

    public MallOrderException() {
    }

    public MallOrderException(String message) {
        super(message);
    }

    public MallOrderException(String message, Throwable cause) {
        super(message, cause);
    }

    public MallOrderException(Throwable cause) {
        super(cause);
    }

    public MallOrderException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public int getCode() {
        return code;
    }

    public MallOrderException setCode(int code) {
        this.code = code;
        return this;
    }
}
