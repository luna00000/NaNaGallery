package com.netease.snailreader.service.readtime.api;

import java.util.List;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderExpress;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelResult;
import com.netease.snailreader.service.readtime.api.entity.pay.MallPayRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.PayInfo;
import com.netease.snailreader.service.readtime.api.exception.MallOrderException;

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
    long createOrder(MallOrderRequest request) throws MallOrderException;

    /**
     * 取消订单
     */
    YanXuanOrderCancelResult cancelOrder(String orderNo) throws MallOrderException;

    /**
     * 确认收货
     */
    void confirmOrder(String orderNo, String packageId) throws MallOrderException;

    /**
     * 确认收货
     */
    void confirmOrder(String orderNo) throws MallOrderException;

    /**
     * 获取物流轨迹
     */
    List<MallOrderExpress> getExpress(long orderId) throws MallOrderException;

    /**
     * 获取支付参数
     * <p>
     * 此接口不会检查订单的状态和价格，请在调用端做好验证
     */
    PayInfo getMallPayParams(MallPayRequest payRequest);
}
