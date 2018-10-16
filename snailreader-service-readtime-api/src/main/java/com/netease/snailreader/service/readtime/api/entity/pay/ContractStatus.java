package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author xuqiang
 */
public class ContractStatus implements Serializable {

    private static final long serialVersionUID = 7288669472551195570L;

    private boolean contractSuccess;

    private boolean tradeSuccess;

    public boolean isContractSuccess() {
        return contractSuccess;
    }

    public void setContractSuccess(boolean contractSuccess) {
        this.contractSuccess = contractSuccess;
    }

    public boolean isTradeSuccess() {
        return tradeSuccess;
    }

    public void setTradeSuccess(boolean tradeSuccess) {
        this.tradeSuccess = tradeSuccess;
    }
}
