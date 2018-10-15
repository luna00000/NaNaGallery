package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author xuqiang
 */
public class ContractCallbackResult implements Serializable {

    private static final long serialVersionUID = -6045286018069630088L;

    private boolean success = false;

    private String returnMsg = null;

    public boolean isSuccess() {
        return success;
    }

    public ContractCallbackResult setSuccess(boolean success) {
        this.success = success;
        return this;
    }

    public String getReturnMsg() {
        return returnMsg;
    }

    public ContractCallbackResult setReturnMsg(String returnMsg) {
        this.returnMsg = returnMsg;
        return this;
    }
}
