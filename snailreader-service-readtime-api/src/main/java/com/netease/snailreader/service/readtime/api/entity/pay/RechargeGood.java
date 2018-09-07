package com.netease.snailreader.service.readtime.api.entity.pay;

/**
 * @author baizhichao
 */
public class RechargeGood extends Good {

    private long rechargeGoodId;

    private boolean defaultOption;

    public long getRechargeGoodId() {
        return rechargeGoodId;
    }

    public void setRechargeGoodId(long rechargeGoodId) {
        this.rechargeGoodId = rechargeGoodId;
    }

    public boolean isDefaultOption() {
        return defaultOption;
    }

    public void setDefaultOption(boolean defaultOption) {
        this.defaultOption = defaultOption;
    }

}
