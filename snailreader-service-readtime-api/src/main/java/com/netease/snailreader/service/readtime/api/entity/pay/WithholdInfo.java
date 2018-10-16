package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author xuqiang
 */
public class WithholdInfo implements Serializable {

    private static final long serialVersionUID = 3951730378585738965L;

    private boolean withhold;

    private long lastWithholdTime;

    private int contractType;

    private long contractTime;

    private ReadTimeGood withholdGood;

    public boolean isWithhold() {
        return withhold;
    }

    public void setWithhold(boolean withhold) {
        this.withhold = withhold;
    }

    public long getLastWithholdTime() {
        return lastWithholdTime;
    }

    public void setLastWithholdTime(long lastWithholdTime) {
        this.lastWithholdTime = lastWithholdTime;
    }

    public int getContractType() {
        return contractType;
    }

    public void setContractType(int contractType) {
        this.contractType = contractType;
    }

    public long getContractTime() {
        return contractTime;
    }

    public void setContractTime(long contractTime) {
        this.contractTime = contractTime;
    }

    public ReadTimeGood getWithholdGood() {
        return withholdGood;
    }

    public void setWithholdGood(ReadTimeGood withholdGood) {
        this.withholdGood = withholdGood;
    }
}
