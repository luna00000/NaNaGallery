package com.netease.snailreader.service.readtime.impl.business.facade;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.message.SendMessage;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.common.util.NumberUtil;
import com.netease.snailreader.service.readtime.api.PayService;
import com.netease.snailreader.service.readtime.api.YanXuanService;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderExpress;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderSkuDetail;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.BaseYanXuanResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanExceptionInfo;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanExpressDetailInfo;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanExpressResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanExpressResult;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelCallback;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderPackage;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderPackageCallback;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderResult;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderSku;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanSkuCheckCallback;
import com.netease.snailreader.service.readtime.api.entity.pay.RefundRequest;
import com.netease.snailreader.service.readtime.api.exception.MallNetworkException;
import com.netease.snailreader.service.readtime.api.exception.MallSkuOutOfStockException;
import com.netease.snailreader.service.readtime.impl.business.message.listener.mall.MallMessageListener;
import com.netease.snailreader.service.readtime.impl.business.service.RefundTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderDetailService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderExpressService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderPackageService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallPaymentService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallRefundResultService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallRefundService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallSkuService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.MallOrderRefundStatus;
import com.netease.snailreader.service.readtime.impl.constant.RefundType;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.YanXuanCancelStatus;
import com.netease.snailreader.service.readtime.impl.constant.YanXuanOrderStatus;
import com.netease.snailreader.service.readtime.impl.constant.YanXuanPackageStatus;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderDetail;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderPackage;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallPayment;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallRefund;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallRefundResult;
import com.netease.snailreader.service.readtime.impl.entity.yanxuan.YanXuanOrderRefundResult;
import com.netease.snailreader.service.readtime.impl.entity.yanxuan.YanXuanRefundAddress;
import com.netease.snailreader.service.readtime.impl.entity.yanxuan.YanXuanRefundExpressConfirm;
import com.netease.snailreader.service.readtime.impl.entity.yanxuan.YanXuanRefundReject;
import com.netease.snailreader.service.readtime.impl.entity.yanxuan.YanXuanRefundSystemCancel;
import com.netease.snailreader.service.readtime.impl.task.MallOrderTask;
import com.netease.snailreader.service.readtime.impl.util.MallUtil;

/**
 * @author xuqiang
 * @since 2019-02-26
 */
@Service
public class MallOrderFacade implements MallMessageListener {

    private static final Logger logger = LoggerFactory.getLogger("MALL");

    private static final Logger mallLogger = LoggerFactory.getLogger("MALL_MESSAGE");

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(MallOrderFacade.class);

    @Autowired
    private MallOrderService mallOrderService;

    @Autowired
    private MallOrderDetailService mallOrderDetailService;

    @Autowired
    private MallPaymentService mallPaymentService;

    @Autowired
    private MallOrderPackageService mallOrderPackageService;

    @Autowired
    private MallOrderExpressService mallOrderExpressService;

    @Autowired
    private YanXuanService yanXuanService;

    @Autowired
    private MallSkuService mallSkuService;

    @Autowired
    private PayService payService;

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private NkvService nkvService;

    @Autowired
    private MallRefundService mallRefundService;

    @Autowired
    private RefundTradeService refundTradeService;

    @Autowired
    private MallRefundResultService mallRefundResultService;

    @Transactional(rollbackFor = Exception.class)
    public MallOrder createOrder(MallOrderRequest orderRequest) {
        List<MallOrderSkuDetail> skuDetails = orderRequest.getSkuDetails();
        for (MallOrderSkuDetail skuDetail : skuDetails) {
            int count = mallSkuService.decInventory(skuDetail.getSkuId(), skuDetail.getBuyCount());
            if (count != 1) {
                throw new MallSkuOutOfStockException();
            }
        }
        MallOrder mallOrder = MallOrder.newInstance(orderRequest);
        int insertCount = mallOrderService.insertOrder(mallOrder);
        if (insertCount != 1) {
            throw new IllegalStateException("add mall order error");
        }
        List<MallOrderDetail> mallOrderDetails = orderRequest.getSkuDetails().stream().map(skuDetail -> MallOrderDetail
                .newInstance(mallOrder, skuDetail)).collect(Collectors.toList());
        insertCount = mallOrderDetailService.insertOrderDetails(mallOrderDetails);
        if (insertCount != orderRequest.getSkuDetails().size()) {
            throw new IllegalStateException("add mall order details error");
        }
        return mallOrder;
    }

    @Transactional
    public void freeInternalInventory(Map<String, Integer> skuCountMap) {
        if (skuCountMap == null || skuCountMap.isEmpty()) {
            return;
        }
        for (Map.Entry<String, Integer> skuCountEntry : skuCountMap.entrySet()) {
            mallSkuService.incInventory(skuCountEntry.getKey(), skuCountEntry.getValue());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                 routingKey = "mall.order.paid",
                 body = "#order.getOrderId()")
    public void mallOrderPaid(MallOrder order, MallPayment payment) {
        mallOrderService.updateOrderAsPaid(order);
        mallPaymentService.addMallPayment(payment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onOrderPaid(MallOrder mallOrder) {
        YanXuanOrderResponse response;
        try {
            response = yanXuanService.preCreateOrderPaid(mallOrder.getOrderIdInString());
        } catch (Exception ex) {
            mallLogger.error("request yanXuanPreCreateOrderPaid api failed", ex);
            throw new MallNetworkException(ex);
        }
        MallUtil.handleYanXuanResponse(response);
        YanXuanOrderResult orderResult = response.getParsedResult();
        if (orderResult == null || CollectionUtils.isEmpty(orderResult.getOrderPackages())) {
            mallLogger.error("yanXuanPreCreateOrderPaid orderResult not valid");
            throw new MallNetworkException();
        }
        if (!YanXuanOrderStatus.PAYED.getStringValue().equalsIgnoreCase(orderResult.getOrderStatus())) {
            mallLogger.error("yanXuanOrderStatus not expected, expected 'PAYED' but actual: {}, orderId: {}",
                             orderResult.getOrderStatus(), mallOrder.getOrderId());
            return;
        }

        List<MallOrderPackage> existPackages = mallOrderPackageService.getPackages(mallOrder.getOrderId());
        if (existPackages.size() > 0) {
            return;
        }
        List<MallOrderPackage> orderPackages = orderResult.getOrderPackages().stream()
                                                          .map((orderPackage -> MallOrderPackage
                                                                  .newInstance(mallOrder, orderPackage)))
                                                          .collect(Collectors.toList());
        mallOrderPackageService.addOrderPackages(orderPackages);
        Map<String, MallOrderPackage> packageMap = orderPackages.stream().collect(
                Collectors.toMap(MallOrderPackage::getPackageId, Function.identity(), (p1, p2) -> p2));
        // 实际下单接口中应该不会包含具体物流信息
        for (YanXuanOrderPackage orderPackage : orderResult.getOrderPackages()) {
            Set<String> skuIds = orderPackage.getOrderSkus().stream().map(YanXuanOrderSku::getSkuId)
                                             .collect(Collectors.toSet());
            mallOrderDetailService.updateExpressInfo(mallOrder.getOrderId(), skuIds, orderPackage.getPackageId(),
                                                     orderPackage.getExpressCompany(), orderPackage.getExpressNo());
            handleExpressDetails(packageMap.get(orderPackage.getPackageId()), orderPackage.getExpressDetailInfos());
        }
    }

    @Override
    public void onOrderCancel(YanXuanOrderCancelCallback callback) {
        MallOrder mallOrder = mallOrderService.getMallOrder(Long.parseLong(callback.getOrderId()));
        if (mallOrder == null) {
            return;
        }
        YanXuanCancelStatus status = YanXuanCancelStatus.parse(callback.getCancelStatus());
        doOrderCancel(mallOrder, status, false, mallOrder.getCancelReason(), callback.getRejectReason());
    }

    @Override
    @Transactional
    public void onOrderDelivered(YanXuanOrderPackageCallback callback) {
        MallOrderPackage orderPackage = mallOrderPackageService.getPackage(String.valueOf(callback.getPackageId()));
        if (orderPackage == null) {
            mallLogger.error("orderPackage not found, packageId: " + callback.getPackageId());
            return;
        }
        if (YanXuanPackageStatus.START_DELIVERY.getStringValue().equalsIgnoreCase(orderPackage.getPackageStatus())) {
            return;
        }
        orderPackage.setPackageStatus(YanXuanPackageStatus.START_DELIVERY.getStringValue());
        orderPackage.setExpCreateTime(callback.getExpCreateTime());
        mallOrderPackageService.updatePackageAsDelivered(orderPackage);
        handleExpressDetails(orderPackage, callback.getExpressDetailInfos());
        MallOrder order = mallOrderService.getMallOrder(orderPackage.getOrderId());
        if (order == null) {
            mallLogger.error("mallOrder not found, packageId: {}, orderId: {}", orderPackage.getPackageId(),
                             orderPackage.getOrderId());
            return;
        }
        if (order.getTradeStatus() == TradeStatus.DELIVERED || order.getTradeStatus() == TradeStatus.RECEIVED) {
            return;
        }
        mallOrderService.updateOrderAsDelivered(orderPackage.getOrderId());
    }

    @Override
    @Transactional
    public void onOrderExceptional(YanXuanExceptionInfo exceptionInfo) {
        MallOrder mallOrder = mallOrderService.getMallOrder(Long.parseLong(exceptionInfo.getOrderId()));
        if (mallOrder == null) {
            mallLogger.error("mallOrder not found, orderId: {}", exceptionInfo.getOrderId());
            return;
        }
        doOrderCancel(mallOrder, YanXuanCancelStatus.ALLOWED, true, "由于系统原因，此订单已被取消，具体原因请咨询客服", null);
    }

    public void doOrderCancel(MallOrder mallOrder, YanXuanCancelStatus cancelStatus, boolean channelCancel,
                              String reason, String rejectReason) {
        if (mallOrder.getTradeStatus() == TradeStatus.CLOSE || mallOrder.getTradeStatus() == TradeStatus.DELIVERED ||
            mallOrder.getTradeStatus() == TradeStatus.RECEIVED) {
            // 已关闭的, 进入发货流程的订单也不更新状态了
            return;
        }
        long orderId = mallOrder.getOrderId();
        long userId = mallOrder.getUserId();
        String orderNo = mallOrder.getOrderNo();
        if (mallOrder.getTradeStatus() == TradeStatus.CREATE) {
            // 创建中的订单更新为订单删除，和定时任务中保持一致
            mallOrderService.updateCreatedOrdersAsDeleted(Collections.singletonList(orderId));
            return;
        }
        if (cancelStatus == YanXuanCancelStatus.ALLOWED) {
            String lockKey = keyMaker.make("mallOrderCancelLock", orderId);
            if (!nkvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
                return;
            }
            transactionSupport.doWithTransaction(() -> {
                try {
                    // free inventory
                    List<MallOrderDetail> mallOrderDetails = mallOrderDetailService
                            .getMallOrderDetails(userId, orderId);
                    for (MallOrderDetail orderDetail : mallOrderDetails) {
                        mallSkuService.incInventory(orderDetail.getSkuId(), orderDetail.getBuyCount());
                    }
                    // refund if paid
                    if (mallOrder.isPaid() && refundTradeService.notRefunded(userId, orderNo)) {
                        int money = mallOrder.getOrderMoney() + mallOrder.getExpFee();
                        RefundRequest refundRequest = new RefundRequest();
                        refundRequest.setUserId(userId).setReason(reason).setTradeNo(mallOrder.getOrderNo())
                                     .setPayMethod(mallOrder.getPayMethod().getStringValue()).setTotalMoney(money)
                                     .setMoney(money).setType(RefundType.ORDER_CANCEL.getIntValue());
                        payService.refund(refundRequest);
                    }
                    if (channelCancel) {
                        mallOrderService.updateOrderAsChannelCancel(orderId, reason);
                    } else {
                        mallOrderService.updateOrderAsCanceled(orderId, reason);
                    }
                } finally {
                    nkvService.remove(lockKey);
                }
            });
        } else if (cancelStatus == YanXuanCancelStatus.AUDIT) {
            if (mallOrder.isPaid()) {
                mallOrderService.updateOrderAsCancelAudit(orderId, reason);
            } else {
                mallOrderService.updateOrderAsCanceled(orderId, reason);
            }
        } else if (cancelStatus == YanXuanCancelStatus.NOT_ALLOWED) {
            if (mallOrder.isPaid()) {
                // 这里将rejectedReason写入到了cancelReason中，不再另开字段存储
                mallOrderService.updateOrderAsCancelRejected(orderId, rejectReason);
            } else {
                mallOrderService.updateOrderAsCanceled(orderId, reason);
                // 未支付的订单取消失败，这种情况不应该发生
                mallLogger.warn("UNPAID order cancel failed, orderId {}, rejectReason: {}", orderId, rejectReason);
            }
        } else {
            mallLogger.error("yanXuan mallOrderCancelStatus not recognized, cancelStatus: {}", cancelStatus);
        }
    }

    @Override
    public void onSkuCheck(YanXuanSkuCheckCallback callback) {
        List<YanXuanSkuCheckCallback.SkuCheck> skuChecks = callback.getSkuChecks();
        for (YanXuanSkuCheckCallback.SkuCheck sku : skuChecks) {
            mallSkuService.syncInventory(String.valueOf(sku.getSkuId()), sku.getCount());
        }
    }

    @Override
    public void onRefundAddress(YanXuanRefundAddress refundAddress) {
        MallRefund refund = mallRefundService.getMallRefund(refundAddress.getApplyId());
        if (refund == null) {
            return;
        }
        refund.setReturnType(refundAddress.getType());
        refund.setReturnAddress(JacksonUtil.toString(refundAddress.getReturnAddr()));
        mallRefundService.update(refund);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onRefundExpressConfirm(YanXuanRefundExpressConfirm expressConfirm) {
        MallRefund refund = mallRefundService.getMallRefund(expressConfirm.getApplyId());
        if (refund == null) {
            return;
        }
        if (refund.getRefundStatus() != MallOrderRefundStatus.DELIVERED.getIntValue()) {
            logger.error("error initial status for refund express confirm, refundId : {}", refund.getRequestId());
            return;
        }
        //修改售后单状态
        refund.setRefundStatus(MallOrderRefundStatus.SUCCESS.getIntValue());
        mallRefundService.update(refund);
        //同步detail状态
        MallOrderDetail orderDetail = mallOrderDetailService
                .getMallOrderDetail(refund.getUserId(), refund.getOrderId(), refund.getSkuId());
        mallOrderDetailService.updateRefundStatus(orderDetail.getId(), refund.getRefundStatus());
    }

    @Override
    public void onRefundResult(YanXuanOrderRefundResult refundResult) {
        MallRefund mallRefund = mallRefundService.getMallRefund(refundResult.getApplyId());
        if (mallRefund.getRefundStatus() != MallOrderRefundStatus.SUCCESS.getIntValue()) {
            //若非确认收货以后的质检结果回调，而是直接退款回调，不予处理，并记录此异常回调信息
            mallRefund.setDenyReason("直接退款回调");
            mallRefundService.update(mallRefund);
            return;
        }
        SqlQuery sqlQuery = new SqlQuery().whereEquals("applyId", refundResult.getApplyId());
        if (mallRefundResultService.selectCount(sqlQuery) > 0) {
            logger.error("multi refund result for applyId : {}", refundResult.getApplyId());
            return;
        }
        List<MallRefundResult> resultList = new ArrayList<>();
        for (YanXuanOrderRefundResult.RefundSku refundSku : refundResult.getRefundSkuList()) {
            for (YanXuanOrderRefundResult.OperateSku operateSku : refundSku.getOperateSkus()) {
                MallRefundResult result = new MallRefundResult();
                result.setApplyId(refundResult.getApplyId());
                result.setOrderId(NumberUtil.parseLong(refundResult.getOrderId(), 0, false));
                result.setCount(refundSku.getCount());
                result.setSkuId(refundSku.getSkuId());
                result.setExceptionType(operateSku.getExceptionType());
                result.setReason(operateSku.getReason());
                result.setStatus(operateSku.getStatus());
                resultList.add(result);
            }
        }
        mallRefundResultService.insert(resultList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onRefundCancel(YanXuanRefundSystemCancel refundCancel) {
        MallRefund mallRefund = mallRefundService.getMallRefund(refundCancel.getApplyId());
        if (mallRefund == null) {
            return;
        }
        //修改售后单状态
        mallRefund.setRefundStatus(MallOrderRefundStatus.SYSTEM_CANCELED.getIntValue());
        mallRefund.setDenyReason(refundCancel.getErrorMsg());
        mallRefundService.update(mallRefund);
        //同步detail状态
        MallOrderDetail orderDetail = mallOrderDetailService
                .getMallOrderDetail(mallRefund.getUserId(), mallRefund.getOrderId(), mallRefund.getSkuId());
        mallOrderDetailService.updateRefundStatus(orderDetail.getId(), mallRefund.getRefundStatus());
    }

    @Override
    public void onRefundReject(YanXuanRefundReject refundReject) {
        //非正常回调不予处理，只记录此异常回调信息
        MallRefund mallRefund = mallRefundService.getMallRefund(refundReject.getApplyId());
        mallRefund.setDenyReason("严选拒绝退款回调，拒绝原因：" + refundReject.getRejectReason());
        mallRefundService.update(mallRefund);
    }

    public void handleExpressDetails(MallOrderPackage orderPackage, List<YanXuanExpressDetailInfo> expressDetailInfos) {
        if (CollectionUtils.isEmpty(expressDetailInfos)) {
            return;
        }
        transactionSupport.doWithTransaction(() -> {
            List<MallOrderExpress> orderExpresses = expressDetailInfos.stream()
                                                                      .map(expressDetailInfo -> buildMallOrderExpress(
                                                                              orderPackage, expressDetailInfo))
                                                                      .collect(Collectors.toList());
            mallOrderExpressService.addMallOrderExpresses(orderExpresses);
            for (YanXuanExpressDetailInfo expressDetailInfo : expressDetailInfos) {
                if (CollectionUtils.isEmpty(expressDetailInfo.getSkus())) {
                    continue;
                }
                List<String> skuIds = expressDetailInfo.getSkus().stream().map(YanXuanOrderSku::getSkuId)
                                                       .collect(Collectors.toList());
                mallOrderDetailService.updateExpressInfo(orderPackage.getOrderId(), skuIds, orderPackage.getPackageId(),
                                                         expressDetailInfo.getExpressCompany(),
                                                         expressDetailInfo.getExpressNo());
            }
        });
    }

    public List<MallOrderExpress> getExpress(Collection<Long> orderIds) {
        List<MallOrderExpress> expresses = mallOrderExpressService.getOrderExpresses(orderIds);
        if (expresses.isEmpty()) {
            return Collections.emptyList();
        }
        long time = System.currentTimeMillis();
        for (MallOrderExpress express : expresses) {
            if (StringUtils.isNotEmpty(express.getExpressTrack()) &&
                time - express.getCreateTime() > Duration.ofDays(20).toMillis()) {
                // 已有物流轨迹信息，发货超过20天后不再从严选更新物流状态
                continue;
            }
            String lockKey = keyMaker.make("mallExpressPullFrequencyLock", express.getId());
            if (!nkvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
                continue;
            }
            if (StringUtils.isEmpty(express.getPackageId()) || StringUtils.isEmpty(express.getExpressCompany()) ||
                StringUtils.isEmpty(express.getExpressNo())) {
                continue;
            }
            YanXuanExpressResponse response;
            try {
                response = yanXuanService.getExpress(String.valueOf(express.getOrderId()), express.getPackageId(),
                                                     express.getExpressCompany(), express.getExpressNo());
            } catch (IOException ex) {
                logger.warn("pull express from yanxuan encounter exception", ex);
                nkvService.remove(lockKey);
                continue;
            }
            if (!response.isSuccess()) {
                // 其他接口错误这里不外抛
                logger.warn("pull express track failed, response: {}", JacksonUtil.toString(response));
                continue;
            }
            YanXuanExpressResult expressResult = response.getParsedResult();
            if (expressResult != null && CollectionUtils.isNotEmpty(expressResult.getContent())) {
                express.setExpressTrack(JacksonUtil.toString(expressResult.getContent()));
                mallOrderExpressService.updateExpressTrack(express);
            }
        }
        return expresses;
    }

    /**
     * @see MallOrderTask#autoReceivePackage()
     */
    @Transactional
    public void confirmOrder(long orderId) {
        List<MallOrderPackage> orderPackages = mallOrderPackageService.getPackages(orderId);
        if (CollectionUtils.isEmpty(orderPackages)) {
            return;
        }
        long time = System.currentTimeMillis();
        for (MallOrderPackage orderPackage : orderPackages) {
            if (YanXuanPackageStatus.WAITING_COMMENT.getStringValue()
                                                    .equalsIgnoreCase(orderPackage.getPackageStatus())) {
                continue;
            }
            String packageId = orderPackage.getPackageId();
            BaseYanXuanResponse response;
            try {
                response = yanXuanService.confirmReceived(String.valueOf(orderId), packageId);
            } catch (IOException ex) {
                throw new MallNetworkException(ex);
            }
            if (response.getCode() == 20110) {
                // 严选包裹尚未发货, 这种情况发生的概率应该很低，在定时任务中再通知
                logger.warn("package not delivered, can't confirmed, packageId: {}", packageId);
                continue;
            } else if (response.getCode() == 10501 || response.getCode() == 20108) {
                // 严选未找到订单或包裹信息, 这种情况不应当发生，如果发生了当做已确认处理
                logger.warn("order or package not found in yanxuan, orderId: {}, packageId: {}", orderId, packageId);
            } else {
                MallUtil.handleYanXuanResponse(response);
            }
            orderPackage.setConfirmTime(time);
            orderPackage.setPackageStatus(YanXuanPackageStatus.WAITING_COMMENT.getStringValue());
            mallOrderPackageService.updatePackageAsConfirmed(orderPackage);
        }
        MallOrder mallOrder = mallOrderService.getMallOrder(orderId);
        if (mallOrder.getTradeStatus() == TradeStatus.RECEIVED) {
            return;
        }
        mallOrder.setTradeStatus(TradeStatus.RECEIVED);
        mallOrder.setConfirmTime(System.currentTimeMillis());
        mallOrderService.updateMallOrderAsReceived(mallOrder);
    }

    public MallOrderExpress buildMallOrderExpress(MallOrderPackage orderPackage,
                                                  YanXuanExpressDetailInfo expressDetailInfo) {
        MallOrderExpress orderExpress = new MallOrderExpress();
        long time = System.currentTimeMillis();
        orderExpress.setUserId(orderPackage.getUserId());
        orderExpress.setOrderId(orderPackage.getOrderId());
        orderExpress.setPackageId(orderPackage.getPackageId());
        orderExpress.setExpressCompany(expressDetailInfo.getExpressCompany());
        orderExpress.setExpressNo(expressDetailInfo.getExpressNo());
        orderExpress.setCreateTime(time);
        orderExpress.setUpdateTime(time);
        return orderExpress;
    }
}
