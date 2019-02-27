package com.netease.snailreader.service.readtime.impl;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.service.readtime.api.MallService;
import com.netease.snailreader.service.readtime.api.YanXuanService;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderSkuDetail;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderSku;
import com.netease.snailreader.service.readtime.api.exception.MallOrderException;
import com.netease.snailreader.service.readtime.impl.business.facade.MallOrderFacade;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallSkuService;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;

/**
 * @author xuqiang
 * @since 2019-02-25
 */
@Service
public class MallServiceImpl implements MallService {

    @Autowired
    private YanXuanService yanXuanService;

    @Autowired
    private MallOrderFacade mallOrderFacade;

    @Autowired
    private MallSkuService mallSkuService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createOrder(MallOrderRequest orderRequest) throws MallOrderException {
        List<MallOrderSkuDetail> skuDetails = orderRequest.getSkuDetails();
        // 内部锁库存 -> 库存不足，报错，不生成订单
        // 生成并保存订单
        // 严选锁库存 -> 库存不足，报错
        // 更新sku库存
        for (MallOrderSkuDetail skuDetail : skuDetails) {
            int count = mallSkuService.decInventory(skuDetail.getSkuId(), skuDetail.getBuyCount());
            if (count != 1) {
                throw new MallOrderException();
            }
        }
        MallOrder order = mallOrderFacade.insertOrder(orderRequest);
        YanXuanOrderRequest request = buildOrderRequest(order, orderRequest);
        try {
            YanXuanOrderResponse response = yanXuanService.preCreateOrder(request);
            if (!response.isSuccess()) {
                throw new MallOrderException();
            }
            // todo
        } catch (IOException ex) {
            throw new MallOrderException();
        }
    }

    private static YanXuanOrderRequest buildOrderRequest(MallOrder order, MallOrderRequest orderRequest) {
        YanXuanOrderRequest request = new YanXuanOrderRequest();
        request.setOrderId(order.getOrderNo());
        request.setReceiverName(orderRequest.getReceiverName());
        request.setReceiverPhone(orderRequest.getReceiverPhone());
        request.setReceiverProvinceName(orderRequest.getReceiverProvinceName());
        request.setReceiverCityName(orderRequest.getReceiverCityName());
        request.setReceiverDistrictName(orderRequest.getReceiverDistrictName());
        request.setReceiverAddressDetail(orderRequest.getReceiverAddressDetail());
        request.setRealPriceInCents(order.getOrderMoney() + order.getExpFee());
        request.setExpFeeInCents(order.getExpFee());
        request.setSubmitTimeMills(order.getCreateTime());
        request.setPayTimeMills(order.getCreateTime());
        request.setPayMethod("unknown");

        List<YanXuanOrderSku> orderSkus = orderRequest.getSkuDetails().stream().map(skuDetail -> {
            YanXuanOrderSku yxOrderSku = new YanXuanOrderSku();
            yxOrderSku.setSkuId(skuDetail.getSkuId());
            yxOrderSku.setProductName(skuDetail.getProductName());
            yxOrderSku.setOriginPriceInCents(skuDetail.getUnitMoney());
            yxOrderSku.setSaleCount(skuDetail.getBuyCount());
            yxOrderSku.setSubtotalAmountInCents(skuDetail.getUnitMoney() * skuDetail.getBuyCount());
            return yxOrderSku;
        }).collect(Collectors.toList());
        request.setOrderSkus(orderSkus);
        return request;
    }
}
