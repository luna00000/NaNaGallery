package com.netease.snailreader.service.readtime.api;

import java.io.IOException;
import java.util.Map;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.BaseYanXuanResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanExpressResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanRefundRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanRefundResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanSku;

/**
 * @author baizhichao
 * 严选接口文档 http://open.you.163.com/doc/API%E6%96%87%E6%A1%A3/1
 */
@DubboService
public interface YanXuanService {

    /**
     * 获取严选sku信息接口
     *
     * @param skuId 严选系统的skuId
     */
    YanXuanSku getSkuInfo(String skuId) throws IOException;

    /**
     * 获取严选sku库存信息接口
     *
     * @param skuId 严选系统的skuId
     * @return 获取失败返回-1
     */
    int getInventory(String skuId) throws IOException;

    /**
     * 严选系统预下单接口，用户下单未支付可以调用此接口占用库存，用户支付后需要通过preCreateOrderPaid通知严选发货
     *
     * @param request 创建订单请求参数
     */
    YanXuanOrderResponse preCreateOrder(YanXuanOrderRequest request) throws IOException;

    /**
     * 通过预下单接口创建的订单支付成功后，调用此接口通知严选发货
     *
     * @param orderId 对应蜗牛系统的orderId
     */
    YanXuanOrderResponse preCreateOrderPaid(String orderId) throws IOException;

    /**
     * 严选直接进入下单并发货的流程，通过这个接口下单要保证业务系统的订单已经支付成功
     *
     * @param request 创建订单请求参数
     */
    YanXuanOrderResponse createOrder(YanXuanOrderRequest request) throws IOException;

    /**
     * 取消严选系统订单接口
     *
     * @param orderId 对应蜗牛系统的orderId
     */
    YanXuanOrderCancelResponse cancelOrder(String orderId) throws IOException;

    /**
     * 取消严选系统订单接口
     *
     * @param orderId   对应蜗牛系统的orderId
     * @param packageId 严选返回的包裹id
     */
    BaseYanXuanResponse confirmReceived(String orderId, String packageId) throws IOException;

    /**
     * 获取物流信息接口
     *
     * @param orderId    对应蜗牛系统的orderId
     * @param packageId  严选返回的包裹id
     * @param expressCom 严选返回的物流公司信息
     * @param expressNo  严选返回的物流单号
     */
    YanXuanExpressResponse getExpress(String orderId, String packageId, String expressCom,
                                      String expressNo) throws IOException;

    /**
     * 申请售后接口
     *
     * @param request 申请售后请求参数信息
     */
    YanXuanRefundResponse applyRefund(YanXuanRefundRequest request) throws IOException;

    /**
     * 取消售后接口
     *
     * @param applyId 严选返回的售后申请id
     */
    BaseYanXuanResponse cancelRefund(String applyId) throws IOException;

    /**
     * 绑定售后物流接口
     *
     * @param applyId         严选返回的售后申请id
     * @param trackingCompany 物流公司
     * @param trackingNum     物流单号
     */
    BaseYanXuanResponse bindRefundExpress(String applyId, String trackingCompany,
                                          String trackingNum) throws IOException;

    /**
     * 严选回调信息签名校验
     *
     * @param map 回调参数信息
     */
    boolean validateSign(Map<String, String> map);
}
