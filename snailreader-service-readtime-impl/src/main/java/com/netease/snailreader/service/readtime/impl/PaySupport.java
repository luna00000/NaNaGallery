package com.netease.snailreader.service.readtime.impl;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.service.readtime.api.entity.pay.Good;
import com.netease.snailreader.service.readtime.api.entity.pay.MallPayRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.PayInfo;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.message.listener.pay.PayMessageListener;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.entity.RefundTrade;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayHelper;

/**
 * @author baizhichao
 */
public class PaySupport implements PayMessageListener {

    protected static final Logger logger = LoggerFactory.getLogger("PAY");

    @Autowired
    private List<PayHelper> payHelpers;

    public PayMethod parsePayMethod(String payMethod) {
        PayMethod payMethodEnum = PayMethod.parse(payMethod);
        if (payMethodEnum == null) {
            throw new ReadTimeServiceException(payMethod + " pay method not support");
        }
        return payMethodEnum;
    }

    public PayHelper getPayHelper(PayMethod payMethod) {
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

    public PayInfo getPayParams(PayTrade trade, Good good, String notifyUrl, Map<String, String> extraMap) {
        PayHelper payHelper = getPayHelper(trade.getPayMethod());
        try {
            Object payParams = payHelper.getPayParams(trade, good, notifyUrl, extraMap);
            return new PayInfo(trade.getPlatformTradeNo(), payParams);
        } catch (Exception e) {
            logger.error("get pay params error", e);
            throw new ReadTimeServiceException(e);
        }
    }

    public PayInfo getPayParams(MallPayRequest payRequest, PayMethod payMethod) {
        PayHelper payHelper = getPayHelper(payMethod);
        try {
            Object payParams = payHelper.getPayParams(payRequest, payMethod);
            return new PayInfo(payRequest.getOrderNo(), payParams);
        } catch (Exception e) {
            logger.error("get pay params error", e);
            throw new RuntimeException(e);
        }
    }

    public PayInfo getPayUrl(PayTrade trade, String notifyUrl, String returnUrl, Map<String, String> extraMap) {
        PayHelper payHelper = getPayHelper(trade.getPayMethod());
        try {
            String payUrl = payHelper.getPayUrl(trade, notifyUrl, returnUrl, extraMap);
            return new PayInfo(trade.getPlatformTradeNo(), payUrl);
        } catch (Exception e) {
            logger.error("get pay url error", e);
            throw new ReadTimeServiceException(e);
        }
    }

    @Override
    public void refund(RefundTrade refundTrade, PayMethod payMethod, int totalMoney) {
        PayHelper payHelper = getPayHelper(payMethod);
        try {
            boolean result = payHelper.refund(refundTrade, totalMoney);
            if (!result) {
                throw new IllegalStateException("refund request return failed, refundNo: " + refundTrade.getRefundNo());
            }
        } catch (Exception e) {
            logger.error("refund error", e);
            throw new RuntimeException(e);
        }
    }
}
