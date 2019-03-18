package com.netease.snailreader.service.readtime.impl.business.message.listener.mall;

import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanExceptionInfo;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelCallback;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderPackageCallback;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanSkuCheckCallback;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;
import com.netease.snailreader.service.readtime.impl.entity.yanxuan.YanXuanOrderRefundResult;
import com.netease.snailreader.service.readtime.impl.entity.yanxuan.YanXuanRefundAddress;
import com.netease.snailreader.service.readtime.impl.entity.yanxuan.YanXuanRefundExpressConfirm;
import com.netease.snailreader.service.readtime.impl.entity.yanxuan.YanXuanRefundReject;
import com.netease.snailreader.service.readtime.impl.entity.yanxuan.YanXuanRefundSystemCancel;

/**
 * @author xuqiang
 * @since 2019-02-28
 */
public interface MallMessageListener {

    void onOrderPaid(MallOrder mallOrder);

    void onOrderCancel(YanXuanOrderCancelCallback callback);

    void onOrderDelivered(YanXuanOrderPackageCallback callback);

    void onOrderExceptional(YanXuanExceptionInfo exceptionInfo);

    void onSkuCheck(YanXuanSkuCheckCallback callback);

    void onRefundAddress(YanXuanRefundAddress refundAddress);

    void onRefundExpressConfirm(YanXuanRefundExpressConfirm expressConfirm);

    void onRefundResult(YanXuanOrderRefundResult refundResult);

    void onRefundCancel(YanXuanRefundSystemCancel refundCancel);

    void onRefundReject(YanXuanRefundReject refundReject);
}
