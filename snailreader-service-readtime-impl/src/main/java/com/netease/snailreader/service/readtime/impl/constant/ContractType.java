package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author xuqiang
 * <p>
 * 签约支付类型
 */
public enum ContractType implements IntEnum {

    // 微信
    WEIXIN(0),

    // 支付宝
    ALIPAY(1);

    private int intValue;

    ContractType(int intValue) {
        this.intValue = intValue;
    }

    @Override
    public int getIntValue() {
        return intValue;
    }

    @Override
    public boolean isNull() {
        return false;
    }
}
