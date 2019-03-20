package com.netease.snailreader.service.readtime.impl.constant;

import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.IntEnum;

/**
 * @author baizhichao
 */
public enum TradeStatus implements IntEnum {

    //已创建（但未经合作方确认, 或过程中出现异常，无法确认合作方是否知道）
    CREATE(-1),

    //未付款
    UNPAID(0),

    //已付款, 且处理完毕
    PAID(10),

    //超时未支付关闭
    CLOSE(20),

    //用户主动取消
    CANCELED(21),

    //取消审核中
    CANCEL_AUDIT(22),

    //合作方取消
    CHANNEL_CANCEL(23),

    //取消被拒(回到待发货状态)
    CANCEL_REJECTED(24),

    //退款
    REFUND(30),

    //已发货
    DELIVERED(40),

    //已收货
    RECEIVED(50),

    ;

    private TradeStatus(int intValue) {
        this.intValue = intValue;
    }

    private int intValue;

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
