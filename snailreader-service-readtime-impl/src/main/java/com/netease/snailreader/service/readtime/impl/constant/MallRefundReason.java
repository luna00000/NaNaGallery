package com.netease.snailreader.service.readtime.impl.constant;

import org.apache.commons.lang3.StringUtils;

import com.netease.snailreader.common.component.enumeration.StringEnum;

public enum MallRefundReason implements StringEnum {

    NORMAL("无理由", 1),

    QUALITY("质量问题", 2);

    private String reason;

    private int refundType;

    MallRefundReason(String reason, int refundType) {
        this.reason = reason;
        this.refundType = refundType;
    }

    @Override
    public String getStringValue() {
        return reason;
    }

    public int getRefundType() {
        return refundType;
    }

    @Override
    public boolean isNull() {
        return false;
    }

    public static MallRefundReason parse(String reason) {
        for (MallRefundReason refundReason : values()) {
            if (StringUtils.equals(refundReason.getStringValue(), reason)) {
                return refundReason;
            }
        }
        return null;
    }
}
