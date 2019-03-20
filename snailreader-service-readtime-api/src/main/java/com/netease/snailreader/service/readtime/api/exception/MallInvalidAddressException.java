package com.netease.snailreader.service.readtime.api.exception;

/**
 * @author xuqiang
 * @since 2019-03-05
 */
public class MallInvalidAddressException extends MallException {

    private static final long serialVersionUID = 7910580823079468292L;

    public MallInvalidAddressException() {
    }

    public MallInvalidAddressException(String message) {
        super(message);
    }

    public MallInvalidAddressException(String message, Throwable cause) {
        super(message, cause);
    }

    public MallInvalidAddressException(Throwable cause) {
        super(cause);
    }

    public MallInvalidAddressException(String message, Throwable cause, boolean enableSuppression,
                                       boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
