package com.netease.snailreader.service.readtime.impl;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
import com.netease.snailreader.service.readtime.impl.helper.mall.yanxuan.YanXuanCallbackHandler;

/**
 * @author baizhichao
 */
@Service
public class YanXuanServiceImpl implements YanXuanService {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private YanXuanRequestService yanXuanRequestService;

    @Autowired(required = false)
    private List<YanXuanCallbackHandler> handlers;

    @Override
    public YanXuanSku getSkuInfo(String skuId) throws IOException {
        return yanXuanRequestService.getSkuInfo(skuId);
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
    public void callback(Map<String, String> map) {
        String sign = map.remove("sign");
        String reSign = yanXuanRequestService.getSign(map);
        if (!StringUtils.equals(sign, reSign)) {
            String msg = String.format("yanxuan callback sign error, map:%s", map.toString());
            logger.error(msg);
            throw new RuntimeException(msg);
        }

        String method = map.get("method");
        if (handlers != null) {
            for (YanXuanCallbackHandler handler : handlers) {
                if (handler.getSupportMethods().contains(method)) {
                    handler.handle(method, map);
                }
            }
        }
    }
}
