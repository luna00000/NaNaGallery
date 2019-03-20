package com.netease.snailreader.service.readtime.api;

import java.util.Collection;
import java.util.List;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderExpress;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.MallRefundRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelResult;
import com.netease.snailreader.service.readtime.api.entity.pay.MallPayRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.PayInfo;
import com.netease.snailreader.service.readtime.api.exception.MallException;

/**
 * @author xuqiang
 * @since 2019-02-25
 * <p>
 * 商城相关接口
 */
@DubboService
public interface MallService {

    /**
     * 生成新订单
     *
     * <p>
     * 此接口不会检查商品和sku的有效性，也不会验证商品的价格和邮费，请在调用端做好验证
     *
     * @return 内部订单号（非orderNo）
     */
    long createOrder(MallOrderRequest request) throws MallException;

    /**
     * 取消订单
     */
    YanXuanOrderCancelResult cancelOrder(long orderId, String cancelReason) throws MallException;

    /**
     * 确认收货
     */
    void confirmOrder(long orderId) throws MallException;

    /**
     * 获取物流轨迹
     */
    List<MallOrderExpress> getExpress(long orderId) throws MallException;

    /**
     * 获取多个订单的物流信息
     */
    List<MallOrderExpress> getExpresses(Collection<Long> orderIds) throws MallException;

    /**
     * 获取支付参数
     * <p>
     * 此接口不会检查订单的状态和价格，请在调用端做好验证
     */
    PayInfo getMallPayParams(MallPayRequest payRequest);

    /**
     * 删除订单
     * <p>
     * 只有在订单终态的订单才能被删除
     */
    void deleteOrder(long orderId);

    /**
     * 发起售后申请，调用方确认售后条件
     */
    void applyRefund(MallRefundRequest refundRequest) throws MallException;

    /**
     * 填写售后物流
     */
    void bindRefundExpress(String trackingCompany, String trackingNum, long requestId);
}
