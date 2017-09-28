package com.netease.snailreader.service.readtime.impl;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.pay.notify.AbstractPayNotify;
import com.netease.snailreader.common.util.StringUtil;
import com.netease.snailreader.service.readtime.api.PayService;
import com.netease.snailreader.service.readtime.api.entity.pay.PayCallbackResult;
import com.netease.snailreader.service.readtime.api.entity.pay.PayInfo;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.facade.ReadTimeFacade;
import com.netease.snailreader.service.readtime.impl.business.service.IapBindService;
import com.netease.snailreader.service.readtime.impl.business.service.ItunesService;
import com.netease.snailreader.service.readtime.impl.business.service.PaymentService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeTradeService;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.entity.Payment;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeTrade;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayHelper;
import com.netease.snailreader.service.readtime.impl.helper.pay.alipay.AlipayNotify;
import com.netease.snailreader.service.readtime.impl.helper.pay.huawei.HuaweipayNotify;
import com.netease.snailreader.service.readtime.impl.helper.pay.weixin.WeixinpayNotify;
import com.netease.snailreader.service.readtime.impl.util.JacksonUtil;

/**
 * @author baizhichao
 */
@Service
public class PayServiceImpl implements PayService {

    private static final Logger logger = LoggerFactory.getLogger("PAY");

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(PayServiceImpl.class);

    @Autowired
    private NkvService nkvService;

    @Autowired
    private ReadTimeGoodService readTimeGoodService;

    @Autowired
    private ReadTimeTradeService readTimeTradeService;

    @Autowired
    private ReadTimeFacade readTimeFacade;

    @Autowired
    private List<PayHelper> payHelpers;

    @Autowired
    private ItunesService itunesService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private IapBindService iapBindService;

    @Override
    public List<ReadTimeGood> getGoods() throws ReadTimeServiceException {
        return readTimeGoodService.getGoods();
    }

    @Override
    public ReadTimeGood getGood(long goodId) throws ReadTimeServiceException {
        return readTimeGoodService.getGood(goodId);
    }

    @Override
    public PayInfo getPayParams(long userId, ReadTimeGood good, String payMethod, String clientPlatform,
                                String deviceId, String ip, String notifyUrl,
                                Map<String, String> extraMap) throws ReadTimeServiceException {
        PayMethod payMethodEnum = parsePayMethod(payMethod);
        PayHelper payHelper = getPayHelper(payMethodEnum);
        try {
            ReadTimeTrade trade = newReadTimeTrade(userId, good, payMethodEnum, clientPlatform, deviceId, ip);
            Object payParams = payHelper.getPayParams(trade, notifyUrl, extraMap);
            return new PayInfo(trade.getTradeNo(), payParams);
        } catch (Exception e) {
            logger.error("get pay params error", e);
            throw new ReadTimeServiceException(e);
        }
    }

    @Override
    public PayInfo getPayUrl(long userId, ReadTimeGood good, String payMethod, String clientPlatform, String deviceId,
                             String ip, String notifyUrl, String returnUrl,
                             Map<String, String> extraMap) throws ReadTimeServiceException {
        PayMethod payMethodEnum = parsePayMethod(payMethod);
        PayHelper payHelper = getPayHelper(payMethodEnum);
        try {
            ReadTimeTrade trade = newReadTimeTrade(userId, good, payMethodEnum, clientPlatform, deviceId, ip);
            String payUrl = payHelper.getPayUrl(trade, notifyUrl, returnUrl, extraMap);
            return new PayInfo(trade.getTradeNo(), payUrl);
        } catch (Exception e) {
            logger.error("get pay url error", e);
            throw new ReadTimeServiceException(e);
        }
    }

    private PayMethod parsePayMethod(String payMethod) {
        PayMethod payMethodEnum = PayMethod.parse(payMethod);
        if (payMethodEnum == null) {
            throw new ReadTimeServiceException(payMethod + " pay method not support");
        }
        return payMethodEnum;
    }

    private PayHelper getPayHelper(PayMethod payMethod) {
        PayHelper helper = null;
        for (PayHelper payHelper : payHelpers) {
            if (payHelper.support(payMethod)) {
                helper = payHelper;
            }
        }
        if (helper == null) {
            throw new ReadTimeServiceException(payMethod + " pay method not support");
        }
        return helper;
    }

    private ReadTimeTrade newReadTimeTrade(long userId, ReadTimeGood good, PayMethod payMethod, String clientPlatform,
                                           String deviceId, String ip) {
        ReadTimeTrade trade = ReadTimeTrade.newInstance(userId, good, payMethod, clientPlatform, deviceId, ip);
        readTimeTradeService.addReadTimeTrade(trade);
        return trade;
    }

    @SuppressWarnings("unchecked")
    @Override
    public PayCallbackResult payCallback(Object callback, String payPlatform) throws ReadTimeServiceException {
        AbstractPayNotify notify = null;
        String returnMsg = null;
        if (PayPlatform.WEIXINPAY.is(payPlatform)) {
            notify = new WeixinpayNotify((String) callback);
            returnMsg = "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
        } else if (PayPlatform.ALIPAY.is(payPlatform)) {
            notify = new AlipayNotify((Map<String, String>) callback);
            returnMsg = "success";
        } else if (PayPlatform.HUAWEI.is(payPlatform)) {
            notify = new HuaweipayNotify((Map<String, String>) callback);
            returnMsg = "{\"result\":0}";
        } else {
            throw new IllegalArgumentException("payPlatform of " + payPlatform + " not support");
        }
        return payCallback(notify, returnMsg);
    }

    private PayCallbackResult payCallback(AbstractPayNotify notify, String msg) {
        PayCallbackResult result = new PayCallbackResult(notify.getTradeNo());

        String className = notify.getClass().getSimpleName();
        if (!notify.validateSign()) {
            logger.error("{} validate sign error, tradeNo:{}", className, notify.getTradeNo());
            return result;
        }

        if (!notify.isSuccess()) {
            logger.warn("{} callback non success, tradeNo:{}", className, notify.getTradeNo());
            return result.setReturnMsg(msg);
        }

        ReadTimeTrade trade = readTimeTradeService.getTradeByTradeNo(notify.getTradeNo());
        if (trade == null) {
            logger.error("can not find tradeNo:{}", notify.getTradeNo());
            return result;
        } else if (trade.getMoney() != notify.getMoneyInCents()) {
            logger.error("trade money mismatch, tradeNo:{}", notify.getTradeNo());
            return result;
        } else if (trade.getTradeStatus() != TradeStatus.UNPAID) {
            return result.setReturnMsg(msg);
        }

        Payment payment = Payment.newInstance(trade, notify);
        readTimeFacade.updateReadTimeTradeAsPaid(trade, payment, notify.getPayTime());

        return result.setSuccess(true).setReturnMsg(msg);
    }

    @Override
    public List<String> appleIapCallback(String receipt, long userId, String clientPlatform, String deviceId,
                                         String ip) throws ReadTimeServiceException {
        ItunesService.ReceiptInfo receiptInfo = null;
        try {
            receiptInfo = itunesService.verifyReceipt(receipt, false);
        } catch (Exception e) {
            throw new ReadTimeServiceException(e);
        }
        if (receiptInfo == null) {
            logger.warn("verify receipt fail, receipt:{}, userId:{}", receipt, userId);
            return null;
        }

        return readTimeFacade.addIapTrades(userId, receiptInfo, clientPlatform, deviceId, ip);
    }

    @Override
    public void appleIapFinish(long userId, Set<String> transactionIds) throws ReadTimeServiceException {
        List<Payment> payments = paymentService.getPayments(PayPlatform.APPLE, transactionIds);
        if (CollectionUtils.isEmpty(payments)) {
            String msg = String
                    .format("payment not exists, transactionIds:%s, userId:%s", StringUtils.join(transactionIds, ','),
                            userId);
            throw new IllegalArgumentException(msg);
        }

        for (Iterator<Payment> it = payments.iterator(); it.hasNext(); ) {
            Payment payment = it.next();
            if (payment.isFinish()) {
                it.remove();
            }
        }

        if (!payments.isEmpty()) {
            paymentService.finishPayments(payments);
        }
    }

    @Override
    public void appleIapNotify(String callback) throws ReadTimeServiceException {
        JsonNode rootNode = JacksonUtil.readTree(callback);
        String notificationType = rootNode.get("notification_type").asText();
        if (StringUtil.in(notificationType, "INITIAL_BUY", "RENEWAL", "INTERACTIVE_RENEWAL")) {
            JsonNode latestReceiptNode = rootNode.get("latest_receipt");
            if (latestReceiptNode == null) {
                return;
            }

            ItunesService.ReceiptInfo receiptInfo = null;
            try {
                receiptInfo = itunesService.verifyReceipt(latestReceiptNode.asText(), false);
            } catch (Exception e) {
                throw new ReadTimeServiceException(e);
            }
            if (receiptInfo == null) {
                logger.warn("verify receipt fail, callback:{}", callback);
                return;
            }

            String clientPlatform = ClientPlatform.IPHONE.getStringValue();
            readTimeFacade.addIapTrades(0, receiptInfo, clientPlatform, null, null);
        } else if (StringUtil.in(notificationType, "CANCEL")) {
            //TODO 取消订阅
        }
    }

    @Override
    public long getAppleIapExpireTime(long userId) throws ReadTimeServiceException {
        List<String> transactionIds = iapBindService.getBindTransactionIds(userId);
        if (CollectionUtils.isEmpty(transactionIds)) {
            return 0;
        }

        String transactionId = transactionIds.get(0);
        return getExpireTime(transactionId);
    }

    private long getExpireTime(String transactionId) {
        String key = keyMaker.make("iapExpireTime", transactionId);
        Object obj = nkvService.get(key);
        if (obj instanceof Long) {
            return (long) obj;
        }

        long expireTime = 0;
        try {
            Payment payment = paymentService.getPayment(PayPlatform.APPLE, transactionId);
            if (payment != null) {
                String receipt = paymentService.getReceipt(payment);
                ItunesService.ReceiptInfo receiptInfo = itunesService.verifyReceipt(receipt, false);
                if (receiptInfo.isSingle()) {
                    ItunesService.SingleReceiptInfo singleReceiptInfo = (ItunesService.SingleReceiptInfo) receiptInfo;
                    if (singleReceiptInfo.hasLatestInfo()) {
                        expireTime = singleReceiptInfo.getLatestReceiptInfo().getExpireTime();
                    }
                }
                nkvService.set(key, expireTime, DateConstants.SECONDS_PER_MINUTE);
            }
        } catch (Exception e) {
            logger.error("get iap expire time error, transactionId:{}", transactionId, e);
        }
        return expireTime;
    }
}
