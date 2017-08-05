package com.netease.snailreader.service.readtime.api.exception;

/**
 * @author baizhichao
 */
public class ReadTimeServiceException extends RuntimeException {
    private static final long serialVersionUID = -2309441106034884393L;

    private int code;

    public ReadTimeServiceException() {
    }

    public ReadTimeServiceException(String message) {
        super(message);
    }

    public ReadTimeServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    public ReadTimeServiceException(Throwable cause) {
        super(cause);
    }

    public ReadTimeServiceException(String message, Throwable cause, boolean enableSuppression,
                                    boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public int getCode() {
        return code;
    }

    public ReadTimeServiceException setCode(int code) {
        this.code = code;
        return this;
    }
}
