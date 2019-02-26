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
     * 创建严选系统订单接口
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
