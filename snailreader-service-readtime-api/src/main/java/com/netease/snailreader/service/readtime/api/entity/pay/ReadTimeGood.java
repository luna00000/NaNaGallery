package com.netease.snailreader.service.readtime.api.entity.pay;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * @author baizhichao
 */
public class ReadTimeGood extends Good {

    private long goodId;

    /**
     * 标记图片url，一般用于活动强调突出
     */
    private String markImageUrl;

    private int days;

    private int originalMoney;

    private String userGroupIds;

    public long getGoodId() {
        return goodId;
    }

    public void setGoodId(long goodId) {
        this.goodId = goodId;
    }

    public String getMarkImageUrl() {
        return markImageUrl;
    }

    public void setMarkImageUrl(String markImageUrl) {
        this.markImageUrl = markImageUrl;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public int getOriginalMoney() {
        return originalMoney;
    }

    public void setOriginalMoney(int originalMoney) {
        this.originalMoney = originalMoney;
    }

    public String getUserGroupIds() {
        return userGroupIds;
    }

    public void setUserGroupIds(String userGroupIds) {
        this.userGroupIds = userGroupIds;
    }

    public boolean isAutoRenewable() {
        return getItunesId() != null && getItunesId().contains("_renewable");
    }
    
    @JsonIgnore
    public Set<Long> getUserGroupIdsSet() {
        if (getUserGroupIds() == null) {
            return Collections.emptySet();
        }

        Set<Long> set = new HashSet<>();
        for (String part : getUserGroupIds().split(",")) {
            if (part.matches("\\d+")) {
                set.add(Long.valueOf(part));
            }
        }
        return set;
    }
}
