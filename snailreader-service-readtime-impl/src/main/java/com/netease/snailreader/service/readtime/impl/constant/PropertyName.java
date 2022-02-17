package com.netease.snailreader.service.readtime.impl.constant;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.StringEnum;

public enum PropertyName implements StringEnum {

    /**
     * ************ 公共配置参数 ************
     */

    /**
     * 点赞送时长消耗时长配置(分钟)
     */
    LIKE_CONSUME_READTIME("LIKE_CONSUME_READTIME"),

    /**
     * 客户端每日免费时长配置(分钟)
     */
    CLIENT_FREE_TIME_EVERY_DAY("CLIENT_FREE_TIME_EVERY_DAY"),

    /**
     * 可免费阅读的WIFI配置
     */
    FREE_WIFI_CONFIG("FREE_WIFI_CONFIG"),

    /**
     *
     */
    ACTIVITY_1Y7D_CONFIG("ACTIVITY_1Y7D_CONFIG"),

    // 最近阅读满时长发送发起共读私信配置
    SEND_SHARE_READ_INVITE_MESSAGE_CONFIG("SEND_SHARE_READ_INVITE_MESSAGE_CONFIG"),

    /**
     * ************ 私人配置参数 ************
     */
    //客户端1.3.0及以上阅读时长初始化蜗牛壳
    INIT_COIN_1_3_0("INIT_COIN_1.3.0"),

    // 每人只发送一次邀请私信
    SEND_SHARE_READ_INVITE_MESSAGE("SEND_SHARE_READ_INVITE_MESSAGE"),

    //余额迁移
    TRANSFER_BALANCE("TRANSFER_BALANCE"),

    //蜗牛壳迁移
    TRANSFER_COIN("TRANSFER_COIN"),

    //兑换书籍迁移
    TRANSFER_BOOK_EXCHANGE("TRANSFER_BOOK_EXCHANGE"),

    //可用阅读时长
    TRANSFER_EXPIRE_READ_TIME("TRANSFER_EXPIRE_READ_TIME"),
    ;

    private PropertyName(String stringValue) {
        this.stringValue = stringValue;
    }

    private final String stringValue;

    @Override
    @JsonValue
    public String getStringValue() {
        return stringValue;
    }

    @Override
    public boolean isNull() {
        return false;
    }

    @JsonCreator
    public static PropertyName parse(String stringValue) {
        return parse(stringValue, null);
    }

    public static PropertyName parse(String stringValue, PropertyName defaultValue) {
        for (PropertyName userProperty : values()) {
            if (StringUtils.equalsIgnoreCase(userProperty.getStringValue(), stringValue)) {
                return userProperty;
            }
        }
        return defaultValue;
    }
}
