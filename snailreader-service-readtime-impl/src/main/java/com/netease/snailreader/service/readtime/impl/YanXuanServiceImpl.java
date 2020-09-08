package com.netease.snailreader.service.readtime.impl;

import java.io.IOException;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.Service;
import org.springframework.beans.factory.annotation.Autowired;

import com.google.common.collect.Maps;
import com.netease.snailreader.service.readtime.api.YanXuanService;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.BaseYanXuanResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanExpressResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanRefundRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanRefundResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanSku;
import com.netease.snailreader.service.readtime.impl.business.service.mall.YanXuanRequestService;

/**
 * @author baizhichao
 */
@Service
public class YanXuanServiceImpl implements YanXuanService {

    @Autowired
    private YanXuanRequestService yanXuanRequestService;

    @Override
    public YanXuanSku getSkuInfo(String skuId) throws IOException {
        return yanXuanRequestService.getSkuInfo(skuId);
    }

    @Override
    public int getInventory(String skuId) throws IOException {
        return yanXuanRequestService.getInventory(skuId);
    }

    @Override
    public YanXuanOrderResponse preCreateOrder(YanXuanOrderRequest request) throws IOException {
        return yanXuanRequestService.preCreateOrder(request);
    }

    @Override
    public YanXuanOrderResponse preCreateOrderPaid(String orderId) throws IOException {
        return yanXuanRequestService.preCreateOrderPaid(orderId);
    }

    @Override
    public YanXuanOrderResponse createOrder(YanXuanOrderRequest request) throws IOException {
        return yanXuanRequestService.createOrder(request);
    }

    @Override
    public YanXuanOrderCancelResponse cancelOrder(String orderId) throws IOException {
        return yanXuanRequestService.cancelOrder(orderId);
    }

    @Override
    public BaseYanXuanResponse confirmReceived(String orderId, String packageId) throws IOException {
        return yanXuanRequestService.confirmReceived(orderId, packageId);
    }

    @Override
    public YanXuanExpressResponse getExpress(String orderId, String packageId, String expressCom,
                                             String expressNo) throws IOException {
        return yanXuanRequestService.getExpress(orderId, packageId, expressCom, expressNo);
    }

    @Override
    public YanXuanRefundResponse applyRefund(YanXuanRefundRequest request) throws IOException {
        return yanXuanRequestService.applyRefund(request);
    }

    @Override
    public BaseYanXuanResponse cancelRefund(String applyId) throws IOException {
        return yanXuanRequestService.cancelRefund(applyId);
    }

    @Override
    public BaseYanXuanResponse bindRefundExpress(String applyId, String trackingCompany,
                                                 String trackingNum) throws IOException {
        return yanXuanRequestService.bindRefundExpress(applyId, trackingCompany, trackingNum);
    }

    @Override
    public boolean validateSign(Map<String, String> map) {
        Map<String, String> copy = Maps.newHashMap(map);
        String sign = copy.remove("sign");
        String reSign = yanXuanRequestService.getSign(copy);
        return StringUtils.equals(sign, reSign);
    }
}
