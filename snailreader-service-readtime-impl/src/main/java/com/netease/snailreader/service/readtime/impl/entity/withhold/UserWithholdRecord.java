package com.netease.snailreader.service.readtime.impl.entity.withhold;

import java.io.Serializable;

/**
 * @author xuqiang
 * <p>
 * 用户签约授权扣款回调信息记录
 */
public class UserWithholdRecord implements Serializable {

    private static final long serialVersionUID = -4721224476244062715L;

    private long contractId;

    private long userId;

    private String contractText;

    private String uncontractText;

    public long getContractId() {
        return contractId;
    }

    public void setContractId(long contractId) {
        this.contractId = contractId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getContractText() {
        return contractText;
    }

    public void setContractText(String contractText) {
        this.contractText = contractText;
    }

    public String getUncontractText() {
        return uncontractText;
    }

    public void setUncontractText(String uncontractText) {
        this.uncontractText = uncontractText;
    }

    public static UserWithholdRecord newInstance(long id, long userId, String contractText) {
        UserWithholdRecord record = new UserWithholdRecord();
        record.setContractId(id);
        record.setUserId(userId);
        record.setContractText(contractText);
        return record;
    }
}
