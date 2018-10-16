package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;
import com.netease.snailreader.common.component.enumeration.StringEnum;

/**
 * @author xuqiang
 */
public interface PayContract {

    enum Status implements IntEnum {

        // 签约失败
        FAILED(-2),

        // 已解约或合约到期
        INVALID(-1),

        // 已创建，未确认
        CREATE(0),

        // 已签约
        VALID(1);

        private int intValue;

        Status(int intValue) {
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

    enum GoodStatus implements IntEnum {

        // 已创建，未确认
        CREATE(-1),

        // 无效
        INVALID(0),

        // 有效
        VALID(1);

        private int intValue;

        GoodStatus(int intValue) {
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

    enum Type implements IntEnum {

        // 微信
        WEIXIN(0),

        // 支付宝
        ALIPAY(1);

        private int intValue;

        Type(int intValue) {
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

    enum Action implements StringEnum {

        // 签约
        ADD("ADD"),

        // 解约
        DELETE("DELETE");

        private String stringValue;

        Action(String stringValue) {
            this.stringValue = stringValue;
        }

        @Override
        public String getStringValue() {
            return stringValue;
        }

        @Override
        public boolean isNull() {
            return false;
        }
    }
}
