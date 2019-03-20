package com.netease.snailreader.service.readtime.impl.constant;

import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author xuqiang
 * @since 2019-02-28
 */
public enum YanXuanCancelStatus implements IntEnum {

    // 不允许取消
    NOT_ALLOWED(0),

    // 可取消
    ALLOWED(1),

    // 待审核
    AUDIT(2);

    private int value;

    YanXuanCancelStatus(int value) {
        this.value = value;
    }

    @Override
    public int getIntValue() {
        return value;
    }

    @Override
    public boolean isNull() {
        return false;
    }

    public static YanXuanCancelStatus parse(int intValue) {
        for (YanXuanCancelStatus status : values()) {
            if (intValue == status.getIntValue()) {
                return status;
            }
        }
        return null;
    }
}
