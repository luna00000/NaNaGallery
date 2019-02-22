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
 */
@DubboService
public interface YanXuanService {

    YanXuanSku getSkuInfo(String skuId) throws IOException;

    YanXuanOrderResponse createOrder(YanXuanOrderRequest request) throws IOException;

    YanXuanOrderCancelResponse cancelOrder(String orderId) throws IOException;

    BaseYanXuanResponse confirmReceived(String orderId, String packageId) throws IOException;

    YanXuanExpressResponse getExpress(String orderId, String packageId, String expressCom,
                                      String expressNo) throws IOException;

    YanXuanRefundResponse applyRefund(YanXuanRefundRequest request) throws IOException;

    BaseYanXuanResponse cancelRefund(String applyId) throws IOException;

    BaseYanXuanResponse bindRefundExpress(String applyId, String trackingCompany,
                                          String trackingNum) throws IOException;

    void callback(Map<String, String> map);
}
