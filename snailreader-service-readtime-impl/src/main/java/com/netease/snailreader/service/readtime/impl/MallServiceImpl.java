package com.netease.snailreader.service.readtime.impl;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.MallService;
import com.netease.snailreader.service.readtime.api.YanXuanService;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderExpress;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderSkuDetail;
import com.netease.snailreader.service.readtime.api.entity.mall.MallRefundRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.BaseYanXuanResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanApplySku;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelResult;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderSku;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanRefundRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanRefundResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanRefundResult;
import com.netease.snailreader.service.readtime.api.entity.pay.MallPayRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.PayInfo;
import com.netease.snailreader.service.readtime.api.exception.MallException;
import com.netease.snailreader.service.readtime.api.exception.MallNetworkException;
import com.netease.snailreader.service.readtime.impl.business.facade.MallOrderFacade;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderDetailService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderPackageService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallRefundService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.MallOrderRefundStatus;
import com.netease.snailreader.service.readtime.impl.constant.MallRefundReason;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.YanXuanCancelStatus;
import com.netease.snailreader.service.readtime.impl.constant.YanXuanPackageStatus;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderDetail;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderPackage;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallRefund;
import com.netease.snailreader.service.readtime.impl.task.MallOrderTask;
import com.netease.snailreader.service.readtime.impl.util.MallUtil;

/**
 * @author xuqiang
 * @since 2019-02-25
 */
@Service
public class MallServiceImpl extends PaySupport implements MallService {

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(MallServiceImpl.class);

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

    @Autowired
    @Qualifier("redisKvService")
    private KvService kvService;

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private MallOrderPackageService mallOrderPackageService;

    /**
     * 如遇到下单错误，无法确认严选那边下单是否成功，需要在定时任务中取消严选订单，释放严选库存
     *
     * @see MallOrderTask#freeCreatedOrders()
     */
    @Override
    public long createOrder(MallOrderRequest orderRequest) throws MallException {
        MallOrder order = mallOrderFacade.createOrder(orderRequest);
        YanXuanOrderRequest request = buildOrderRequest(order, orderRequest);
        YanXuanOrderResponse response;
        try {
            response = yanXuanService.preCreateOrder(request);
        } catch (IOException ex) {
            throw new MallNetworkException(ex);
        }
        if (!response.isSuccess()) {
            // 这里不用保证与整体的事务性，如果失败也可通过库存同步来释放内部库存
            Map<String, Integer> skuCountMap = orderRequest.getSkuDetails().stream().collect(
                    Collectors.toMap(MallOrderSkuDetail::getSkuId, MallOrderSkuDetail::getBuyCount));
            mallOrderFacade.freeInternalInventory(skuCountMap);
        }
        MallUtil.handleYanXuanResponse(response);
        mallOrderService.updateOrderAsUnpaid(order.getOrderId());
        return order.getOrderId();
    }

    @Override
    public YanXuanOrderCancelResult cancelOrder(long orderId, String cancelReason) throws MallException {
        MallOrder mallOrder = mallOrderService.getMallOrder(orderId);
        if (mallOrder == null) {
            throw new IllegalStateException("mall order not found");
        }
        YanXuanOrderCancelResponse response;
        try {
            response = yanXuanService.cancelOrder(mallOrder.getOrderIdInString());
        } catch (IOException ex) {
            throw new MallNetworkException(ex);
        }
        MallUtil.handleYanXuanResponse(response);
        YanXuanCancelStatus status = YanXuanCancelStatus.parse(response.getParsedResult().getCancelStatus());
        String rejectReason = response.getParsedResult().getRejectReason();
        mallOrderFacade.doOrderCancel(mallOrder, status, false, cancelReason, rejectReason);
        if (!mallOrder.isPaid()) {
            // 未支付的订单一定返回取消成功
            response.getParsedResult().setCancelStatus(YanXuanCancelStatus.ALLOWED.getIntValue());
        }
        return response.getParsedResult();
    }

    @Override
    public void confirmOrder(long orderId) throws MallException {
        mallOrderFacade.confirmOrder(orderId);
    }

    @Override
    public List<MallOrderExpress> getExpress(long orderId) throws MallException {
        return mallOrderFacade.getExpress(Collections.singleton(orderId));
    }

    @Override
    public List<MallOrderExpress> getExpresses(Collection<Long> orderIds) throws MallException {
        return mallOrderFacade.getExpress(orderIds);
    }

    @Override
    public PayInfo getMallPayParams(MallPayRequest payRequest) {
        PayMethod payMethod = PayMethod.parse(payRequest.getPayMethod());
        if (payMethod == null) {
            throw new IllegalStateException("pay method not valid");
        }
        //因商户号切换，使用不同的payMethod区分不同时期产生的订单
        if (payMethod == PayMethod.ALIPAY_SDK) {
            payMethod = PayMethod.ALIPAY_SDK_MALL;
        } else if (payMethod == PayMethod.WEIXINPAY_SDK) {
            payMethod = PayMethod.WEIXINPAY_SDK_MALL;
        }

        PayInfo payInfo = getPayParams(payRequest, payMethod);
        mallOrderService.updatePayMethod(payRequest.getOrderId(), payMethod);
        return payInfo;
    }

    @Override
    public void deleteOrder(long orderId) {
        mallOrderService.deleteOrder(orderId);
    }

    private static YanXuanOrderRequest buildOrderRequest(MallOrder order, MallOrderRequest orderRequest) {
        YanXuanOrderRequest request = new YanXuanOrderRequest();
        request.setOrderId(order.getOrderIdInString());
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
            String skuId = skuDetail.getSkuId();
            int realPrice = skuDetail.getUnitMoney();
            if (CommonConfig.DEV_MODE) {
                // 测试的特殊sku价格调整为固定的，避免严选频繁邮件报警
                if ("10019005".equalsIgnoreCase(skuId)) {
                    realPrice = 7099;
                } else if ("1087002".equalsIgnoreCase(skuId)) {
                    realPrice = 11620;
                } else if ("10038001".equalsIgnoreCase(skuId)) {
                    realPrice = 1000;
                }
            }
            yxOrderSku.setSkuId(skuDetail.getSkuId());
            yxOrderSku.setProductName(skuDetail.getProductName());
            yxOrderSku.setOriginPriceInCents(skuDetail.getUnitMoney());
            yxOrderSku.setOriginPriceInCents(realPrice);
            yxOrderSku.setSaleCount(skuDetail.getBuyCount());
            yxOrderSku.setSubtotalAmountInCents(realPrice * skuDetail.getBuyCount());
            return yxOrderSku;
        }).collect(Collectors.toList());
        request.setOrderSkus(orderSkus);
        return request;
    }

    @Override
    public void applyRefund(MallRefundRequest refundRequest) throws MallException {
        String lockKey = keyMaker.make("applyRefund", refundRequest.getOrderId() + refundRequest.getSkuId());
        if (!kvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            return;
        }
        try {
            MallOrder order = mallOrderService.getMallOrder(refundRequest.getOrderId());
            if (order.getTradeStatus().getIntValue() < TradeStatus.DELIVERED.getIntValue()) {
                throw new MallException("order have not delivered");
            }
            MallOrderDetail orderDetail = mallOrderDetailService
                    .getMallOrderDetail(order.getUserId(), order.getOrderId(), refundRequest.getSkuId());
            SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", order.getUserId())
                                              .andEquals("orderId", order.getOrderId())
                                              .andEquals("skuId", refundRequest.getSkuId());
            List<MallRefund> refundList = mallRefundService.selectListNoLimit(sqlQuery);
            int refundCount = 0;
            for (MallRefund refund : refundList) {
                if (refund.getRefundStatus() != MallOrderRefundStatus.REFUNDED.getIntValue() &&
                    refund.getRefundStatus() != MallOrderRefundStatus.SYSTEM_CANCELED.getIntValue() &&
                    refund.getRefundStatus() != MallOrderRefundStatus.USER_CANCELED.getIntValue()) {
                    throw new MallException("sku refund is ongoing");
                }
                if (refund.getRefundStatus() == MallOrderRefundStatus.REFUNDED.getIntValue()) {
                    refundCount += refund.getCount();
                }
            }
            if (refundCount + refundRequest.getCount() > orderDetail.getBuyCount()) {
                throw new MallException("sku refund count invalid");
            }
            //未确认收货的自动确认收货
            confirmOrder(order.getOrderId());
            //查验申请退货的package是否已成功收货
            MallOrderPackage orderPackage = mallOrderPackageService.getPackage(orderDetail.getPackageId());
            if (!orderPackage.getPackageStatus()
                             .equalsIgnoreCase(YanXuanPackageStatus.WAITING_COMMENT.getStringValue())) {
                throw new MallException("confirm package failed");
            }
            //生成退货请求
            MallRefund mallRefund = insertMallRefund(refundRequest, order, orderDetail);
            //向严选发起退货请求
            YanXuanRefundResponse response = yanXuanService.applyRefund(getYanXuanRefundRequest(order, mallRefund));
            if (!response.isSuccess()) {
                String msg = String
                        .format("yanxuan service error, statusCode:%s, msg:%s", response.getCode(), response.getMsg());
                throw new MallException(msg);
            }
            YanXuanRefundResult refundResult = response.getParsedResult();
            mallRefund.setRefundStatus(refundResult.getStatus() == 0 ? MallOrderRefundStatus.WAIT_DELIVERY.getIntValue()
                                                                     : refundResult.getStatus());
            mallRefund.setApplyId(refundResult.getApplyId());
            mallRefund.setReturnType(refundResult.getReturnType());
            mallRefund.setDenyReason(refundResult.getDenyReason());
            transactionSupport.doWithTransaction(() -> {
                mallRefundService.update(mallRefund);
                //更新orderDetail退货状态
                mallOrderDetailService.updateRefundStatus(orderDetail.getId(), mallRefund.getRefundStatus());
            });
        } catch (IOException e) {
            throw new MallNetworkException(e);
        } finally {
            kvService.remove(lockKey);
        }
    }

    private MallRefund insertMallRefund(MallRefundRequest refundRequest, MallOrder order, MallOrderDetail orderDetail) {
        MallRefund mallRefund = new MallRefund();
        mallRefund.setUserId(order.getUserId());
        mallRefund.setOrderId(order.getOrderId());
        mallRefund.setPackageId(orderDetail.getPackageId());
        mallRefund.setSkuId(refundRequest.getSkuId());
        mallRefund.setCount(refundRequest.getCount());
        mallRefund.setUnitMoney(orderDetail.getUnitMoney());
        mallRefund.setTotalExpFee(orderDetail.getTotalExpFee());
        mallRefund.setTotalMoney(orderDetail.getUnitMoney() * refundRequest.getCount());
        mallRefund.setApplyUserName(JacksonUtil.readTree(order.getReceiverInfo()).get("receiverName").asText());
        mallRefund.setApplyUserPhone(JacksonUtil.readTree(order.getReceiverInfo()).get("receiverPhone").asText());
        mallRefund.setRefundReason(refundRequest.getRefundReason());
        mallRefund.setRefundReasonDesc(refundRequest.getRefundReasonDesc());
        mallRefund.setRefundPicUrls(refundRequest.getPicUrls());
        //初始化为取消状态，防止占用售后数量
        mallRefund.setRefundStatus(MallOrderRefundStatus.SYSTEM_CANCELED.getIntValue());
        mallRefund.setPlatform(order.getPlatform());
        mallRefund.setDeviceId(order.getDeviceId());
        mallRefund.setChannelId(order.getChannelId());
        mallRefund.setIp(order.getIp());
        mallRefundService.insert(mallRefund);
        return mallRefund;
    }

    private YanXuanRefundRequest getYanXuanRefundRequest(MallOrder order, MallRefund mallRefund) {
        List<YanXuanApplySku.Picture> applyPicList = null;
        if (StringUtils.isNotBlank(mallRefund.getRefundPicUrls())) {
            //处理退货图片
            applyPicList = Arrays.stream(mallRefund.getRefundPicUrls().split(","))
                                 .map(url -> new YanXuanApplySku.Picture().setUrl(url).setFileName(
                                         url.substring(url.lastIndexOf('.') + 1))).collect(Collectors.toList());
        }
        YanXuanRefundRequest yanXuanRefundRequest = new YanXuanRefundRequest();
        yanXuanRefundRequest.setOrderId(String.valueOf(order.getOrderId()))
                            .setRequestId(String.valueOf(mallRefund.getRequestId())).setApplyUser(
                new YanXuanRefundRequest.ApplyUser().setName(mallRefund.getApplyUserName())
                                                    .setMobile(mallRefund.getApplyUserPhone())).setApplySku(
                new YanXuanApplySku().setPackageId(mallRefund.getPackageId()).setSkuId(mallRefund.getSkuId())
                                     .setCount(mallRefund.getCount()).setApplySkuReason(
                        new YanXuanApplySku.Reason().setReason(mallRefund.getRefundReason())
                                                    .setReasonDesc(mallRefund.getRefundReasonDesc()))
                                     .setOriginalPriceInCents(mallRefund.getUnitMoney())
                                     .setSubtotalPriceInCents(mallRefund.getTotalMoney()).setApplyPicList(applyPicList))
                            .setAsCustomInfo(new YanXuanRefundRequest.AsCustomInfo().setTemplateType(1).setTemplateData(
                                    new YanXuanRefundRequest.TemplateData().setAuditInfo(
                                            new YanXuanRefundRequest.AuditInfo().setAuditRes(2).setAuditType(
                                                    MallRefundReason.parse(mallRefund.getRefundReason())
                                                                    .getRefundType()))));
        return yanXuanRefundRequest;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindRefundExpress(String trackingCompany, String trackingNum, long requestId) {
        MallRefund mallRefund = mallRefundService.getMallRefund(requestId);
        if (mallRefund == null) {
            throw new IllegalStateException("mall refund not found");
        }
        if (StringUtils.isBlank(mallRefund.getApplyId())) {
            throw new IllegalStateException("refund apply id not exist");
        }
        //严选绑定售后物流
        try {
            BaseYanXuanResponse response = yanXuanService
                    .bindRefundExpress(mallRefund.getApplyId(), trackingCompany, trackingNum);
            if (!response.isSuccess()) {
                String msg = String
                        .format("yanxuan service error, statusCode:%s, msg:%s", response.getCode(), response.getMsg());
                throw new MallException(msg);
            }
        } catch (IOException e) {
            throw new MallNetworkException(e);
        }
        //更新蜗牛库，状态变为已寄送
        mallRefund.setRefundStatus(MallOrderRefundStatus.DELIVERED.getIntValue());
        mallRefund.setTrackingCompany(trackingCompany);
        mallRefund.setTrackingNum(trackingNum);
        mallRefundService.update(mallRefund);
        //更新orderDetail退货状态
        MallOrderDetail orderDetail = mallOrderDetailService
                .getMallOrderDetail(mallRefund.getUserId(), mallRefund.getOrderId(), mallRefund.getSkuId());
        mallOrderDetailService.updateRefundStatus(orderDetail.getId(), mallRefund.getRefundStatus());
    }
}
