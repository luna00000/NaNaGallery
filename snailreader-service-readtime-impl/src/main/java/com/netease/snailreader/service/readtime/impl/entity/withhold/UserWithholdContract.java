package com.netease.snailreader.service.readtime.impl.entity.withhold;

import java.io.Serializable;

import com.netease.snailreader.common.ext.mybatis.annotation.KeyProperty;
import com.netease.snailreader.service.readtime.impl.constant.PayContract;

/**
 * @author xuqiang
 */
public class UserWithholdContract implements Serializable {

    private static final long serialVersionUID = -5400588849740066568L;

    @KeyProperty
    private long id;

    private long userId;

    private int status;

    private int type;

    private String contractId;

    private String wxPlanId;

    private long createTime;

    private long contractTime;

    private long uncontractTime;

    private String alipayId;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getContractId() {
        return contractId;
    }

    public void setContractId(String contractId) {
        this.contractId = contractId;
    }

    public String getWxPlanId() {
        return wxPlanId;
    }

    public void setWxPlanId(String wxPlanId) {
        this.wxPlanId = wxPlanId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getContractTime() {
        return contractTime;
    }

    public void setContractTime(long contractTime) {
        this.contractTime = contractTime;
    }

    public long getUncontractTime() {
        return uncontractTime;
    }

    public void setUncontractTime(long uncontractTime) {
        this.uncontractTime = uncontractTime;
    }

    public String getAlipayId() {
        return alipayId;
    }

    public void setAlipayId(String alipayId) {
        this.alipayId = alipayId;
    }

    public static UserWithholdContract newInstance(long userId, PayContract.Type type) {
        UserWithholdContract contract = new UserWithholdContract();
        contract.setUserId(userId);
        contract.setType(type.getIntValue());
        contract.setStatus(PayContract.Status.CREATE.getIntValue());
        contract.setCreateTime(System.currentTimeMillis());
        return contract;
    }
}
