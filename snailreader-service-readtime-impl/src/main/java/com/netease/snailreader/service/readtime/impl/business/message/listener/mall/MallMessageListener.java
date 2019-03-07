package com.netease.snailreader.service.readtime.impl.business.message.listener.mall;

import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanExceptionInfo;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelCallback;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderPackageCallback;
import com.netease.snailreader.service.readtime.impl.entity.yanxuan.YanXuanRefundAddress;

/**
 * @author xuqiang
 * @since 2019-02-28
 */
public interface MallMessageListener {

    void onOrderPaid(long orderId);

    void onOrderCancel(YanXuanOrderCancelCallback callback);

    void onOrderDelivered(YanXuanOrderPackageCallback callback);

    void onOrderExceptional(YanXuanExceptionInfo exceptionInfo);

    void onRefundAddress(YanXuanRefundAddress refundAddress);
}
