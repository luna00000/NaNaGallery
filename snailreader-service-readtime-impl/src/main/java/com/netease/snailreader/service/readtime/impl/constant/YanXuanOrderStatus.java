package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.StringEnum;

/**
 * @author xuqiang
 * @since 2019-03-04
 */
public enum YanXuanOrderStatus implements StringEnum {

    // 未付款
    WAITING_PAY("WAITING_PAY"),

    // 已付款
    PAYED("PAYED"),

    // 客服取消
    KF_CANCEL("KF_CANCEL"),

    // 取消待审核
    CANCELLING("CANCELLING"),

    // 用户付款后取消
    USER_PAYED_CANCEL("USER_PAYED_CANCEL"),

    ;

    private String value;

    YanXuanOrderStatus(String value) {
        this.value = value;
    }

    @Override
    public String getStringValue() {
        return value;
    }

    @Override
    public boolean isNull() {
        return false;
    }
}
