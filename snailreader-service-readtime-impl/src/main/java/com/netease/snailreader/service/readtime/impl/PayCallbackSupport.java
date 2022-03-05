package com.netease.snailreader.service.readtime.impl;

import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.common.component.pay.alipay2.AbstractAlipayNotify;
import com.netease.snailreader.common.component.pay.meizu.MeizuPay;
import com.netease.snailreader.common.component.pay.notify.AbstractContractNotify;
import com.netease.snailreader.common.component.pay.notify.AbstractPayNotify;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayCore;
import static com.netease.snailreader.common.component.pay.weixin.WeixinpayCore.decryptCallback;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.api.entity.pay.ContractCallbackResult;
import com.netease.snailreader.service.readtime.api.entity.pay.PayCallbackResult;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.facade.CommonTradeFacade;
import com.netease.snailreader.service.readtime.impl.business.facade.MallOrderFacade;
import com.netease.snailreader.service.readtime.impl.business.facade.ReadTimeFacade;
import com.netease.snailreader.service.readtime.impl.business.facade.RechargeFacade;
import com.netease.snailreader.service.readtime.impl.business.service.CommonTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.ItunesService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.RechargeTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.RefundTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdContractService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdRecordService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PayContract;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.constant.RefundStatus;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.TradeType;
import com.netease.snailreader.service.readtime.impl.entity.Payment;
import com.netease.snailreader.service.readtime.impl.entity.RechargePayment;
import com.netease.snailreader.service.readtime.impl.entity.RefundTrade;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallPayment;
import com.netease.snailreader.service.readtime.impl.entity.trade.CommonTrade;
import com.netease.snailreader.service.readtime.impl.entity.trade.ReadTimeTrade;
import com.netease.snailreader.service.readtime.impl.entity.trade.RechargeTrade;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdContract;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdGood;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdRecord;
import com.netease.snailreader.service.readtime.impl.helper.pay.alipay.AlipayConstants;
import com.netease.snailreader.service.readtime.impl.helper.pay.alipay.AlipayContractNotify;
import com.netease.snailreader.service.readtime.impl.helper.pay.alipay.AlipayNotify;
import com.netease.snailreader.service.readtime.impl.helper.pay.huawei.HuaweipayConstants;
import com.netease.snailreader.service.readtime.impl.helper.pay.huawei.HuaweipayNotify;
import com.netease.snailreader.service.readtime.impl.helper.pay.meizu.MeizuPayConfig;
import com.netease.snailreader.service.readtime.impl.helper.pay.meizu.MeizuPayConstants;
import com.netease.snailreader.service.readtime.impl.helper.pay.meizu.MeizuPayNotify;
import com.netease.snailreader.service.readtime.impl.helper.pay.oppo.OppoPayConstants;
import com.netease.snailreader.service.readtime.impl.helper.pay.oppo.OppoPayNotify;
import com.netease.snailreader.service.readtime.impl.helper.pay.weixin.WeixinContractNotify;
import com.netease.snailreader.service.readtime.impl.helper.pay.weixin.WeixinpayConfig;
import com.netease.snailreader.service.readtime.impl.helper.pay.weixin.WeixinpayConstants;
import com.netease.snailreader.service.readtime.impl.helper.pay.weixin.WeixinpayNotify;
import com.netease.snailreader.service.readtime.impl.helper.pay.xiaomi.XiaomipayConstants;
import com.netease.snailreader.service.readtime.impl.helper.pay.xiaomi.XiaomipayNotify;

/**
 * @author baizhichao
 */
public class PayCallbackSupport extends PaySupport {

    private static final Logger mallLogger = LoggerFactory.getLogger("MALL_MESSAGE");

    @Autowired
    private ReadTimeTradeService readTimeTradeService;

    @Autowired
    private ReadTimeFacade readTimeFacade;

    @Autowired
    private RechargeTradeService rechargeTradeService;

    @Autowired
    private RechargeFacade rechargeFacade;

    @Autowired
    private MallOrderService mallOrderService;

    @Autowired
    private MallOrderFacade mallOrderFacade;

    @Autowired
    private ItunesService itunesService;

    @Autowired
    private UserWithholdContractService userWithholdContractService;

    @Autowired
    private UserWithholdRecordService userWithholdRecordService;

    @Autowired
    private UserWithholdGoodService userWithholdGoodService;

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private ReadTimeGoodService readTimeGoodService;

    @Autowired
    private RefundTradeService refundTradeService;

    @Autowired
    private MeizuPay meizuPay;

    @Autowired
    private CommonTradeService commonTradeService;

    @Autowired
    private CommonTradeFacade commonTradeFacade;

    @SuppressWarnings("unchecked")
    public PayCallbackResult payCallback(Object callback, String payPlatform) throws ReadTimeServiceException {
        AbstractPayNotify notify;
        String successMsg;
        if (PayPlatform.WEIXINPAY.is(payPlatform)) {
            notify = new WeixinpayNotify((String) callback);
            successMsg = WeixinpayConstants.SUCCESS_MSG;
        } else if (PayPlatform.ALIPAY.is(payPlatform)) {
            notify = new AlipayNotify((Map<String, String>) callback);
            successMsg = AlipayConstants.SUCCESS_MSG;
        } else if (PayPlatform.HUAWEI.is(payPlatform)) {
            notify = new HuaweipayNotify((Map<String, String>) callback);
            successMsg = HuaweipayConstants.SUCCESS_MSG;
        } else if (PayPlatform.MEIZU.is(payPlatform)) {
            notify = new MeizuPayNotify((Map<String, String>) callback);
            successMsg = MeizuPayConstants.SUCCESS_MSG;
        } else if (PayPlatform.OPPO.is(payPlatform)) {
            notify = new OppoPayNotify((Map<String, String>) callback);
            successMsg = OppoPayConstants.SUCCESS_MSG;
        } else if (PayPlatform.XIAOMI.is(payPlatform)) {
            notify = new XiaomipayNotify((Map<String, String>) callback);
            successMsg = XiaomipayConstants.SUCCESS_MSG;
        } else {
            throw new IllegalArgumentException("payPlatform of " + payPlatform + " not support");
        }

        String className = notify.getClass().getSimpleName();
        if (!notify.validateSign()) {
            logger.error("{} validate sign error, tradeNo:{}", className, notify.getTradeNo());
            return new PayCallbackResult(notify.getTradeNo());
        }
        if (!notify.isSuccess()) {
            logger.warn("{} callback non success, tradeNo:{}", className, notify.getTradeNo());
            return new PayCallbackResult(notify.getTradeNo()).setReturnMsg(successMsg);
        }

        // 魅族支付需要双重验证
        if (PayPlatform.MEIZU.is(payPlatform) &&
            !meizuPay.doubleCheck(MeizuPayConfig.APP, (Map<String, String>) callback)) {
            logger.error("{} callback double check failed, tradeNo: {}", className, notify.getTradeNo());
            return new PayCallbackResult(notify.getTradeNo());
        }

        if (notify.getTradeNo().startsWith(TradeType.READ_TIME_TRADE.getPrefix())) {
            return readTimeTradeCallback(notify, successMsg);
        } else if (notify.getTradeNo().startsWith(TradeType.RECHARGE_TRADE.getPrefix())) {
            return rechargeTradeCallback(notify, successMsg);
        } else if (notify.getTradeNo().startsWith(TradeType.MALL_TRADE.getPrefix())) {
            return mallTradeCallback(notify, successMsg);
        } else if (notify.getTradeNo().startsWith(TradeType.BOOK_REVIEW_COURSE.getPrefix())) {
            return commonTradeCallback(notify, successMsg);
        }
        throw new IllegalStateException("trade of " + notify.getTradeNo() + " not support");
    }

    @SuppressWarnings("unchecked")
    public ContractCallbackResult contractCallback(Object callback, String platform) throws ReadTimeServiceException {
        AbstractContractNotify notify;
        String successMsg;
        if (PayPlatform.WEIXINPAY.is(platform)) {
            notify = new WeixinContractNotify((String) callback);
            successMsg = WeixinpayConstants.SUCCESS_MSG;
        } else if (PayPlatform.ALIPAY.is(platform)) {
            notify = new AlipayContractNotify((Map<String, String>) callback);
            successMsg = AlipayConstants.SUCCESS_MSG;
        } else {
            throw new IllegalArgumentException("contract platform of " + platform + " not supported");
        }
        String className = notify.getClass().getSimpleName();
        if (!notify.validateSign()) {
            logger.error("{} validate sign error, contractId: {}", className, notify.getInnerContractId());
            return new ContractCallbackResult().setReturnMsg(successMsg);
        }
        if (!notify.isSuccess()) {
            logger.error("{} callback non success, contractId: {}", className, notify.getInnerContractId());
            return new ContractCallbackResult().setReturnMsg(successMsg);
        }
        return readTimeContractCallback(notify, successMsg);
    }

    private PayCallbackResult readTimeTradeCallback(final AbstractPayNotify notify, String successMsg) {
        PayCallbackResult result = new PayCallbackResult(notify.getTradeNo());
        final ReadTimeTrade trade = readTimeTradeService.getTradeByTradeNo(notify.getTradeNo());
        if (trade == null) {
            logger.error("can not find trade of tradeNo:{}", notify.getTradeNo());
            return result.setReturnMsg(successMsg);
        }
        final ReadTimeGood good = readTimeGoodService.getGood(trade.getGoodId());
        if (good == null) {
            logger.error("can not find good : {} in tradeNo:{}", trade.getGoodId(), notify.getTradeNo());
            return result;
        }

        PayMethod payMethod = trade.getPayMethod();
        if (payMethod.needCheckMoney() && trade.getMoney() != notify.getMoneyInCents()) {
            logger.error("trade money mismatch, tradeNo:{}", notify.getTradeNo());
            return result;
        }

        if (trade.getTradeStatus() != TradeStatus.UNPAID) {
            return result.setReturnMsg(successMsg);
        }

        transactionSupport.doWithTransaction(() -> {
            Payment payment = Payment.newInstance(trade, notify);
            readTimeFacade.updateReadTimeTradeAsPaid(trade, payment, notify.getPayTime());
            if (good.isWithhold()) {
                long userId = trade.getUserId();
                long payTime = notify.getPayTime();
                UserWithholdGood withholdGood = userWithholdGoodService.getNextWithholdTime(userId);
                if (withholdGood == null) {
                    logger.warn("withhold good not found, userId: {}, tradeNo: {}", userId, notify.getTradeNo());
                    return;
                }
                long nextTime = withholdGood.getNextWithholdTime();
                if (nextTime < payTime) {
                    // 首次扣费或中间发生了续费中断（用户账户余额不足等）
                    nextTime = payTime;
                }
                nextTime += (long) withholdGood.getDays() * DateConstants.MILLS_PER_DAY;
                if (nextTime < payTime) {
                    logger.error("calc next withhold time error, userId: {}, tradeNo: {}", userId, notify.getTradeNo());
                }
                userWithholdGoodService.updateNextWithholdTime(userId, nextTime);
            }
        });
        return result.setSuccess(true).setReturnMsg(successMsg);
    }

    private ContractCallbackResult readTimeContractCallback(final AbstractContractNotify notify, String successMsg) {
        ContractCallbackResult result = new ContractCallbackResult();
        final String contractAction = notify.getContractAction();
        final long id = Long.parseLong(notify.getInnerContractId());
        final UserWithholdContract contract = userWithholdContractService.getContractById(id);
        if (contract == null) {
            logger.error("can not find contract of contract:{}", notify.getInnerContractId());
            return result.setReturnMsg(successMsg);
        }
        transactionSupport.doWithTransaction(() -> {
            if (contractAction.equals(PayContract.Action.ADD.getStringValue())) {
                String wxPlanId = null;
                String alipayId = null;
                if (notify instanceof WeixinContractNotify) {
                    wxPlanId = ((WeixinContractNotify) notify).getPlanId();
                } else if (notify instanceof AlipayContractNotify) {
                    alipayId = ((AlipayContractNotify) notify).getAlipayUserId();
                }
                userWithholdContractService.updateSignContract(id, notify.getContractId(), wxPlanId, alipayId);
                UserWithholdRecord record = UserWithholdRecord.newInstance(id, contract.getUserId(),
                                                                           notify.toJsonString());
                userWithholdRecordService.addUserWithholdRecord(record);
                userWithholdGoodService.updateContractGood(contract.getUserId(), contract.getId());
            } else if (contractAction.equals(PayContract.Action.DELETE.getStringValue())) {
                userWithholdContractService.updateCancelContract(notify.getContractId());
                userWithholdRecordService.updateCancelUserWithholdRecord(id, notify.toJsonString());
                userWithholdGoodService.updateContractCancel(contract.getUserId(), contract.getId());
            } else {
                logger.error("contract action not supported: {}", notify.toJsonString());
            }
        });
        return result.setSuccess(true).setReturnMsg(successMsg);
    }

    private PayCallbackResult rechargeTradeCallback(AbstractPayNotify notify, String successMsg) {
        PayCallbackResult result = new PayCallbackResult(notify.getTradeNo());
        RechargeTrade trade = rechargeTradeService.getTradeByRechargeNo(notify.getTradeNo());
        if (trade == null) {
            logger.error("can not find recharge of rechargeNo:{}", notify.getTradeNo());
            return result.setReturnMsg(successMsg);
        }

        PayMethod payMethod = trade.getPayMethod();
        if (payMethod.needCheckMoney() && trade.getMoney() != notify.getMoneyInCents()) {
            logger.error("recharge money mismatch, rechargeNo:{}", notify.getTradeNo());
            return result;
        }

        if (trade.getTradeStatus() != TradeStatus.UNPAID) {
            return result.setReturnMsg(successMsg);
        }

        RechargePayment payment = RechargePayment.newInstance(trade, notify);
        rechargeFacade.updateRechargeTradeAsPaid(trade, payment, notify.getPayTime());

        return result.setSuccess(true).setReturnMsg(successMsg);
    }

    /**
     * 注意事项:
     * 1. 支付宝退款会给原订单发送回调：
     * 全额退款情况：trade_status= TRADE_CLOSED，而refund_status=REFUND_SUCCESS
     * 非全额退款情况：trade_status= TRADE_SUCCESS，而refund_status=REFUND_SUCCESS
     * 目前TRADE_CLOSED状态暂未处理
     * <p>
     * 2. 如果增加支付方式，最好在此更新order的payMethod，而不在获取支付参数时
     *
     * @see AbstractAlipayNotify#isSuccess()
     */
    private PayCallbackResult mallTradeCallback(AbstractPayNotify notify, String successMsg) {
        String orderNo = notify.getTradeNo();
        PayCallbackResult result = new PayCallbackResult(orderNo);
        if (notify instanceof AlipayNotify && ((AlipayNotify) notify).isRefundSync()) {
            alipayRefundSyncCallback((AlipayNotify) notify);
            return result;
        }
        MallOrder order = mallOrderService.getMallOrder(orderNo);
        if (order == null) {
            mallLogger.error("can not find mall order of orderNo: {}", orderNo);
            return result;
        }
        if (order.getOrderMoney() + order.getExpFee() != notify.getMoneyInCents()) {
            mallLogger.error("order money not match, orderNo: {}", orderNo);
            return result;
        }
        if (order.getTradeStatus() != TradeStatus.UNPAID) {
            mallLogger.warn("mall order tradeStatus not expected, expected: UNPAID, actual: {}, tradeNo: {}",
                            order.getTradeStatus(), orderNo);
            return result.setReturnMsg(successMsg);
        }
        order.setPayTime(notify.getPayTime());
        order.setPayNo(notify.getTransactionId());
        order.setTradeStatus(TradeStatus.PAID);
        PayPlatform payPlatform = order.getPayMethod().getPayPlatform();
        if ((notify instanceof AlipayNotify && payPlatform != PayPlatform.ALIPAY) ||
            (notify instanceof WeixinpayNotify && payPlatform != PayPlatform.WEIXINPAY)) {
            mallLogger.warn("mall order payMethod not match with callback, this may cause refund problem");
        }
        MallPayment payment = MallPayment.newInstance(order, notify);
        mallOrderFacade.mallOrderPaid(order, payment);

        return result.setSuccess(true).setReturnMsg(successMsg);
    }

    public void alipayRefundSyncCallback(AlipayNotify alipayNotify) {
        String refundNo = alipayNotify.getOutBizNo();
        String tradeNo = alipayNotify.getTradeNo();
        RefundTrade refundTrade = refundTradeService.getRefundTrade(refundNo);
        if (refundTrade == null) {
            mallLogger.error("received refund success callback, but refundTrade not found, refundNo: {}, tradeNo: {}",
                             refundNo, tradeNo);
            return;
        }
        if (refundTrade.getRefundStatus() != RefundStatus.SUCCESS) {
            mallLogger.warn("received refund success callback, but refundTrade status not expected, current status: {}",
                            refundTrade.getRefundStatus());
            refundTrade.setTransactionId(alipayNotify.get("trade_no"));
            refundTrade.setRefundTime(
                    DateUtil.parseDateTime(alipayNotify.get("gmt_refund"), "yy-MM-dd HH:mm:ss.SSS").getMillis());
            refundTrade.setRefundStatus(RefundStatus.SUCCESS);
            int count = refundTradeService.updateByRefundNo(refundTrade, "transactionId", "refundTime", "refundStatus");
            if (count != 1) {
                mallLogger.error("update refundTrade status error, refundNo: {}", refundNo);
            }
        }
    }

    public String weixinpayRefundCallback(String callback) {
        Map<String, String> callbackParams = WeixinpayCore.decodeXml(callback);
        if ("SUCCESS".equalsIgnoreCase(callbackParams.get("return_code")) && callbackParams.containsKey("req_info")) {
            String mchId = callbackParams.get("mch_id");
            String content = decryptCallback(callbackParams.get("req_info"), WeixinpayConfig.getApiKey(mchId));
            Map<String, String> refundParams = WeixinpayCore.decodeXml(content);
            int count;
            RefundTrade refundTrade = new RefundTrade();
            String refundNo = refundParams.get("out_refund_no");
            refundTrade.setRefundNo(refundNo);
            refundTrade.setTransactionId(refundParams.get("transaction_id"));
            if ("SUCCESS".equalsIgnoreCase(refundParams.get("refund_status"))) {
                refundTrade.setRefundStatus(RefundStatus.SUCCESS);
                refundTrade.setRefundTime(
                        DateUtil.parseDateTime(refundParams.get("success_time"), "yy-MM-dd HH:mm:ss").getMillis());
                count = refundTradeService.updateByRefundNo(refundTrade, "refundStatus", "transactionId", "refundTime");
            } else {
                refundTrade.setRefundStatus(RefundStatus.FAIL);
                count = refundTradeService.updateByRefundNo(refundTrade, "refundStatus");
            }
            if (count != 1) {
                mallLogger.error("update refundTrade status error, refundNo: {}", refundNo);
            }
        } else {
            mallLogger.error("weixinpay refund callback with fail, response: {}", callbackParams);
        }

        return WeixinpayConstants.SUCCESS_MSG;
    }

    public ItunesService.ReceiptInfo appleIapCallback(String receipt, long userId, String clientPlatform,
                                                      String deviceId, String channelId, String ip,
                                                      String giftToken) throws ReadTimeServiceException {
        ItunesService.ReceiptInfo receiptInfo = null;
        try {
            receiptInfo = itunesService.verifyReceipt(receipt, false);
        } catch (Exception e) {
            logger.error("verify receipt error, receipt:{}, userId:{}", receipt, userId, e);
            throw new ReadTimeServiceException("verify receipt error, message:" + e.getMessage());
        }
        if (receiptInfo == null) {
            logger.warn("verify receipt fail, receipt:{}, userId:{}", receipt, userId);
            return null;
        }

        //处理时长订单
        readTimeFacade.addIapTrades(userId, receiptInfo, clientPlatform, deviceId, channelId, ip, giftToken);
        //处理充值订单
        rechargeFacade.addIapTrades(userId, receiptInfo, clientPlatform, deviceId, channelId, ip);

        return receiptInfo;
    }

    /**
     * not available anymore
     */
    @Deprecated
    public void appleIapFinish(long userId, Set<String> transactionIds) throws ReadTimeServiceException {
        /*
        List<Payment> payments = paymentService.getPayments(PayPlatform.APPLE, transactionIds);
        if (CollectionUtils.isNotEmpty(payments)) {
            paymentService.finishPayments(payments);
        }

        List<RechargePayment> rechargePayments = rechargePaymentService.getPayments(PayPlatform.APPLE, transactionIds);
        if (CollectionUtils.isNotEmpty(rechargePayments)) {
            rechargePaymentService.finishPayments(rechargePayments);
        }
        */
    }

    public PayCallbackResult commonTradeCallback(final AbstractPayNotify notify, String successMsg) {
        PayCallbackResult result = new PayCallbackResult(notify.getTradeNo());
        CommonTrade trade = commonTradeService.getTrade(notify.getTradeNo());
        if (trade == null) {
            logger.error("can not find trade of tradeNo:{}", notify.getTradeNo());
            return result;
        }
        if (trade.getTradeStatus() != TradeStatus.UNPAID) {
            return result.setReturnMsg(successMsg);
        }

        PayMethod payMethod = trade.getPayMethod();
        if (payMethod.needCheckMoney() && trade.getTotalMoney() != notify.getMoneyInCents()) {
            logger.error("trade money mismatch, tradeNo:{}", notify.getTradeNo());
            return result;
        }
        commonTradeFacade.updateCommonTradeAsPaid(trade, notify.getTransactionId(), notify.getPayTime());
        return result.setSuccess(true).setReturnMsg(successMsg);
    }
}
