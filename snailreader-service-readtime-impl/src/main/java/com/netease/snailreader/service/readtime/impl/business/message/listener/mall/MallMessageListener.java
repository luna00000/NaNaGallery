package com.netease.snailreader.service.readtime.impl.business.message.listener.mall;

/**
 * @author xuqiang
 * @since 2019-02-28
 */
public interface MallMessageListener {

    void onOrderPaid(long orderId);
}
