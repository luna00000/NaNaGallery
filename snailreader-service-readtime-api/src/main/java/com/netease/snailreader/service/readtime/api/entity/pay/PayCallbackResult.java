package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class PayCallbackResult implements Serializable {
    private static final long serialVersionUID = -6123451570531060210L;

    private String tradeNo;

    private boolean success = false;

    private String returnMsg = null;

    public PayCallbackResult() {
    }

    public PayCallbackResult(String tradeNo) {
        this.tradeNo = tradeNo;
    }

    public String getTradeNo() {
        return tradeNo;
    }

    public PayCallbackResult setTradeNo(String tradeNo) {
        this.tradeNo = tradeNo;
        return this;
    }

    public boolean isSuccess() {
        return success;
    }

    public PayCallbackResult setSuccess(boolean success) {
        this.success = success;
        return this;
    }

    public String getReturnMsg() {
        return returnMsg;
    }

    public PayCallbackResult setReturnMsg(String returnMsg) {
        this.returnMsg = returnMsg;
        return this;
    }
}
