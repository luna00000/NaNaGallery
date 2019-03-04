package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.StringEnum;

/**
 * @author xuqiang
 * @since 2019-03-04
 */
public enum YanXuanPackageStatus implements StringEnum {

    // 等待发货
    WAITING_DELIVERY("WAITING_DELIVERY"),

    // 已发货（等待收货）
    START_DELIVERY("START_DELIVERY"),

    // 已收货（等待评论）
    WAITING_COMMENT("WAITING_COMMENT"),

    // 客服取消
    KF_CANCEL("KF_CANCEL"),

    // 用户付款后取消
    USER_PAYED_CANCEL("USER_PAYED_CANCEL"),

    ;

    private String value;

    YanXuanPackageStatus(String value) {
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
