package com.netease.snailreader.service.readtime.impl;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.service.readtime.api.MallService;
import com.netease.snailreader.service.readtime.api.YanXuanService;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderSkuDetail;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.BaseYanXuanResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelResult;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderSku;
import com.netease.snailreader.service.readtime.api.entity.pay.MallPayRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.PayInfo;
import com.netease.snailreader.service.readtime.api.exception.MallOrderException;
import com.netease.snailreader.service.readtime.impl.business.facade.MallOrderFacade;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallSkuService;
import com.netease.snailreader.service.readtime.impl.constant.YanXuanCancelStatus;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;

/**
 * @author xuqiang
 * @since 2019-02-25
 */
@Service
public class MallServiceImpl extends PaySupport implements MallService {

    @Autowired
    private YanXuanService yanXuanService;

    @Autowired
    private MallOrderService mallOrderService;

    @Autowired
    private MallOrderFacade mallOrderFacade;

    @Autowired
    private MallSkuService mallSkuService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public long createOrder(MallOrderRequest orderRequest) throws MallOrderException {
        List<MallOrderSkuDetail> skuDetails = orderRequest.getSkuDetails();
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
                // todo: 部分错误码处理
                throw new MallOrderException();
            }
            return order.getOrderId();
        } catch (IOException ex) {
            throw new MallOrderException();
        }
    }

    @Override
    public YanXuanOrderCancelResult cancelOrder(String orderNo) throws MallOrderException {
        try {
            YanXuanOrderCancelResponse response = yanXuanService.cancelOrder(orderNo);
            if (!response.isSuccess() || response.getParsedResult() == null) {
                // todo:
                throw new MallOrderException();
            }
            int cancelStatus = response.getParsedResult().getCancelStatus();
            if (cancelStatus == YanXuanCancelStatus.ALLOWED.getIntValue()) {
                // 修改状态
                // 增加库存
                //
            } else if (cancelStatus == YanXuanCancelStatus.AUDIT.getIntValue()) {
                mallOrderService.updateMallOrderAsCancelAudit(0);
            }
            return response.getParsedResult();
        } catch (Exception ex) {
            throw new MallOrderException();
        }
    }

    @Override
    public void confirmOrder(String orderNo, String packageId) throws MallOrderException {
        BaseYanXuanResponse response;
        try {
            response = yanXuanService.confirmReceived(orderNo, packageId);
        } catch (Exception ex) {
            throw new MallOrderException();
        }
        if (!response.isSuccess()) {
            throw new MallOrderException();
        }
        mallOrderService.updateMallOrderAsReceived(0);
    }

    @Override
    public PayInfo getMallPayParams(MallPayRequest payRequest) {
        return getPayParams(payRequest);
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
