package com.netease.snailreader.service.readtime.impl.entity.activity;

import java.io.Serializable;

/**
 * Created On 08/03 2017
 * 兑换码，可以兑换时间
 * 此兑换码依附与一个活动Activity，其有效性都需要通过对应的活动来判断
 *
 * @author hzpengjunjian@corp.netease.com
 */
public class GiftCode implements Serializable {

    private static final long serialVersionUID = 5898048629168106742L;

    // unique key
    private String code;

    private String activityCode;

    private int totalCount;

    private int usedCount;

    private long createTime;

    private long updateTime;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getActivityCode() {
        return activityCode;
    }

    public void setActivityCode(String activityCode) {
        this.activityCode = activityCode;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public void setUsedCount(int usedCount) {
        this.usedCount = usedCount;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }
}
