package com.netease.snailreader.service.readtime.impl.constant;

import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.IntEnum;

public enum MallOrderRefundStatus implements IntEnum {

    // （严选）审核中，目前约定严选不会对售后进行审核
    AUDIT(1),

    // （严选）等待用户寄回
    WAIT_DELIVERY(2),

    // （严选）用户已回寄
    DELIVERED(3),

    // （严选）退货成功
    SUCCESS(4),

    // （严选）客服审核不通过
    AUDIT_FAULT(5),

    // （严选）用户取消
    USER_CANCELED(6),

    // （严选）系统取消
    SYSTEM_CANCELED(7),

    // （严选）客服取消
    KF_CANCELED(8),

    // （严选）待客服确认
    WAIT_KF_CONFIRM(9),

    // （严选）客服拒绝
    KF_REJECTED(11),

    //已退款
    REFUNDED(12)

    ;

    private int intValue;

    MallOrderRefundStatus(int value) {
        this.intValue = value;
    }

    @Override
    @JsonValue
    public int getIntValue() {
        return intValue;
    }

    @Override
    public boolean isNull() {
        return false;
    }
}
