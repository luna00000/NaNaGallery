package com.netease.snailreader.service.readtime.impl;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.MallService;
import com.netease.snailreader.service.readtime.api.YanXuanService;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderExpress;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.MallRefundRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.BaseYanXuanResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanApplySku;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelResult;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderSku;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanRefundRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanRefundResult;
import com.netease.snailreader.service.readtime.api.entity.pay.MallPayRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.PayInfo;
import com.netease.snailreader.service.readtime.api.exception.MallException;
import com.netease.snailreader.service.readtime.api.exception.MallNetworkException;
import com.netease.snailreader.service.readtime.impl.business.facade.MallOrderFacade;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderDetailService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallRefundService;
import com.netease.snailreader.service.readtime.impl.constant.MallOrderRefundStatus;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.YanXuanCancelStatus;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderDetail;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallRefund;
import com.netease.snailreader.service.readtime.impl.util.MallUtil;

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
    private MallOrderDetailService mallOrderDetailService;

    @Autowired
    private MallRefundService mallRefundService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public long createOrder(MallOrderRequest orderRequest) throws MallException {
        MallOrder order = mallOrderFacade.createOrder(orderRequest);
        YanXuanOrderRequest request = buildOrderRequest(order, orderRequest);
        YanXuanOrderResponse response;
        try {
            response = yanXuanService.preCreateOrder(request);
        } catch (IOException ex) {
            throw new MallNetworkException(ex);
        }
        MallUtil.handleYanXuanResponse(response);
        mallOrderService.updateMallOrderAsUnpaid(order.getOrderId());
        return order.getOrderId();
    }

    @Override
    public YanXuanOrderCancelResult cancelOrder(String orderNo) throws MallException {
        YanXuanOrderCancelResponse response;
        try {
            response = yanXuanService.cancelOrder(orderNo);
        } catch (IOException ex) {
            throw new MallNetworkException(ex);
        }
        MallUtil.handleYanXuanResponse(response);
        int cancelStatus = response.getParsedResult().getCancelStatus();
        if (cancelStatus == YanXuanCancelStatus.ALLOWED.getIntValue()) {
            // 修改状态
            // 增加库存
            //
        } else if (cancelStatus == YanXuanCancelStatus.AUDIT.getIntValue()) {
            mallOrderService.updateMallOrderAsCancelAudit(0);
        }
        return response.getParsedResult();
    }

    @Override
    public void confirmOrder(String orderNo, String packageId) throws MallException {
        BaseYanXuanResponse response;
        try {
            response = yanXuanService.confirmReceived(orderNo, packageId);
        } catch (Exception ex) {
            throw new MallNetworkException(ex);
        }
        MallUtil.handleYanXuanResponse(response);
        mallOrderService.updateMallOrderAsReceived(0);
    }

    @Override
    public void confirmOrder(String orderNo) throws MallException {

    }

    @Override
    public List<MallOrderExpress> getExpress(long orderId) throws MallException {
        return mallOrderFacade.pullAndUpdateExpressTrack(orderId);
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyRefund(MallRefundRequest refundRequest) throws MallException {
        MallOrder order = mallOrderService.getMallOrder(refundRequest.getOrderId());
        if (order.getTradeStatus() == TradeStatus.DELIVERED) {
            //未确认收货的自动确认收货
            confirmOrder(order.getOrderNo());
        }
        MallOrderDetail orderDetail = mallOrderDetailService
                .getMallOrderDetail(order.getUserId(), order.getOrderId(), refundRequest.getSkuId());
        //生成退货请求
        MallRefund mallRefund = new MallRefund();
        mallRefund.setUserId(order.getUserId());
        mallRefund.setOrderId(order.getOrderId());
        mallRefund.setPackageId(orderDetail.getPackageId());
        mallRefund.setSkuId(refundRequest.getSkuId());
        mallRefund.setCount(refundRequest.getCount());
        mallRefund.setUnitMoney(orderDetail.getUnitMoney());
        mallRefund.setTotalMoney(orderDetail.getUnitMoney() * refundRequest.getCount());
        mallRefund.setApplyUserName(JacksonUtil.readTree(order.getReceiverInfo()).get("receiverName").asText());
        mallRefund.setApplyUserPhone(JacksonUtil.readTree(order.getReceiverInfo()).get("receiverPhone").asText());
        mallRefund.setRefundReason(refundRequest.getRefundReason());
        mallRefund.setRefundReasonDesc(refundRequest.getRefundReasonDesc());
        mallRefundService.insert(mallRefund);
        //向严选发起退货请求
        YanXuanRefundRequest yanXuanRefundRequest = new YanXuanRefundRequest().setOrderId(order.getOrderNo())
                                                                              .setRequestId(String.valueOf(
                                                                                      mallRefund.getRequestId()))
                                                                              .setApplyUser(
                                                                                      new YanXuanRefundRequest.ApplyUser()
                                                                                              .setName(mallRefund
                                                                                                               .getApplyUserName())
                                                                                              .setMobile(mallRefund
                                                                                                                 .getApplyUserPhone()))
                                                                              .setApplySku(new YanXuanApplySku()
                                                                                                   .setPackageId(
                                                                                                           mallRefund
                                                                                                                   .getPackageId())
                                                                                                   .setSkuId(mallRefund
                                                                                                                     .getSkuId())
                                                                                                   .setCount(mallRefund
                                                                                                                     .getCount())
                                                                                                   .setApplySkuReason(
                                                                                                           new YanXuanApplySku.Reason()
                                                                                                                   .setReason(
                                                                                                                           mallRefund
                                                                                                                                   .getRefundReason())
                                                                                                                   .setReasonDesc(
                                                                                                                           mallRefund
                                                                                                                                   .getRefundReasonDesc()))
                                                                                                   .setOriginalPriceInCents(
                                                                                                           mallRefund
                                                                                                                   .getUnitMoney())
                                                                                                   .setSubtotalPriceInCents(
                                                                                                           mallRefund
                                                                                                                   .getTotalMoney()));
        try {
            YanXuanRefundResult refundResult = yanXuanService.applyRefund(yanXuanRefundRequest).getParsedResult();
            mallRefund.setRefundStatus(refundResult.getStatus() == 0 ? MallOrderRefundStatus.WAIT_DELIVERY.getIntValue()
                                                                     : refundResult.getStatus());
            mallRefund.setApplyId(refundResult.getApplyId());
            mallRefund.setReturnType(refundResult.getReturnType());
            mallRefund.setDenyReason(refundResult.getDenyReason());
            mallRefundService.update(mallRefund);
        } catch (IOException e) {
            throw new MallNetworkException(e);
        }
        //更新orderDetail退货状态
        mallOrderDetailService.updateRefundStatus(orderDetail.getId(), mallRefund.getRefundStatus());
    }
}
