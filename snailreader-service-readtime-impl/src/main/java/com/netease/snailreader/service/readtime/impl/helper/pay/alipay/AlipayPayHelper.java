package com.netease.snailreader.service.readtime.impl.helper.pay.alipay;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.pay.alipay2.AlipayPay;
import com.netease.snailreader.common.component.pay.alipay2.AlipayRequest;
import com.netease.snailreader.common.component.pay.alipay2.AlipayRequestV1;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.api.entity.pay.Good;
import com.netease.snailreader.service.readtime.api.entity.pay.MallPayRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.impl.business.service.RefundTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdContractService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdGoodService;
import com.netease.snailreader.service.readtime.impl.constant.PayContract;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.constant.RefundStatus;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
import com.netease.snailreader.service.readtime.impl.entity.RefundTrade;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardCashOutTrade;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdContract;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdGood;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayHelper;

/**
 * @author baizhichao
 */
@Service
public class AlipayPayHelper implements PayHelper {

    protected static final Logger logger = LoggerFactory.getLogger("PAY");

    @Autowired
    private AlipayPay alipayPay;

    @Autowired
    private UserWithholdContractService userWithholdContractService;

    @Autowired
    private UserWithholdGoodService userWithholdGoodService;

    @Autowired
    private RefundTradeService refundTradeService;

    @Override
    public boolean support(PayMethod payMethod) {
        return payMethod.getPayPlatform() == PayPlatform.ALIPAY;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Object getPayParams(PayTrade trade, Good good, String notifyUrl,
                               Map<String, String> extraMap) throws Exception {
        String tradeNo = trade.getPlatformTradeNo();
        long tradeTime = trade.getTradeTime();
        int moneyInCents = trade.getTradeMoneyInCents();
        String goodsName = AlipayConstants.GOODS_NAME;
        AlipayConfig config = (AlipayConfig) trade.getPayMethod().getPayConfig();
        if (good instanceof ReadTimeGood && ((ReadTimeGood) good).isWithhold()) {
            config = AlipayConfig.APP_CONTRACT;
            UserWithholdContract contract = UserWithholdContract
                    .newInstance(trade.getUserId(), PayContract.Type.ALIPAY);
            userWithholdContractService.addUserWithholdContract(contract);
            long goodId = ((ReadTimeGood) good).getGoodId();
            int days = ((ReadTimeGood) good).getDays();
            UserWithholdGood userWithholdGood = UserWithholdGood
                    .newInstance(contract.getId(), trade.getUserId(), goodId, days);
            userWithholdGoodService.addUserWithholdGood(userWithholdGood);
            AlipayRequestV1.AgreementSignParams signParams = new AlipayRequestV1.AgreementSignParams()
                    .setNotifyUrl(AlipayConstants.CONTRACT_NOTIFY_URL)
                    .setExternalAgreementNo(String.valueOf(contract.getId()))
                    .setExternalUserId(String.valueOf(trade.getUserId()));
            AlipayRequestV1 requestV1 = new AlipayRequestV1().setConfig(config).setSignType(config.getSignType())
                                                             .setBody(goodsName).setSubject(goodsName)
                                                             .setTradeNo(tradeNo).setMoneyInCents(moneyInCents)
                                                             .setNotifyUrl(notifyUrl).setRequestFromUrl(
                            AlipayConstants.CONTRACT_REQUEST_FROM_URL).setReturnUrl(AlipayConstants.CONTRACT_RETURN_URL)
                                                             .setAgreementSignParams(signParams);
            return alipayPay.getAppContractPayParams(requestV1);
        } else {
            AlipayRequest request = new AlipayRequest().setConfig(config).setSignType(config.getSignType())
                                                       .setSubject(goodsName).setBody(goodsName).setTradeNo(tradeNo)
                                                       .setTradeTime(tradeTime).setMoneyInCents(moneyInCents)
                                                       .setNotifyUrl(notifyUrl).setExtraBiz(extraMap);
            return alipayPay.getAppPayParams(request);
        }
    }

    @Override
    public Object getPayParams(MallPayRequest payRequest, PayMethod payMethod) {
        AlipayConfig config = (AlipayConfig) payMethod.getPayConfig();
        String name = AlipayConstants.GOODS_NAME;
        AlipayRequest request = new AlipayRequest().setConfig(config).setSignType(config.getSignType()).setSubject(name)
                                                   .setBody(name).setTradeNo(payRequest.getOrderNo())
                                                   .setTradeTime(System.currentTimeMillis())
                                                   .setMoneyInCents(payRequest.getMoneyInCents())
                                                   .setNotifyUrl(payRequest.getNotifyUrl())
                                                   .setExtraBiz(payRequest.getExtraMap());
        return alipayPay.getAppPayParams(request);
    }

    @Override
    public String getPayUrl(PayTrade trade, String notifyUrl, String returnUrl,
                            Map<String, String> extraMap) throws Exception {
        String goodsName = AlipayConstants.GOODS_NAME;
        AlipayConfig config = (AlipayConfig) trade.getPayMethod().getPayConfig();
        AlipayRequest request = new AlipayRequest().setConfig(config).setSignType(config.getSignType())
                                                   .setSubject(goodsName).setBody(goodsName)
                                                   .setTradeNo(trade.getPlatformTradeNo())
                                                   .setTradeTime(trade.getTradeTime())
                                                   .setMoneyInCents(trade.getTradeMoneyInCents())
                                                   .setReturnUrl(returnUrl).setNotifyUrl(notifyUrl)
                                                   .setExtraBiz(extraMap);
        return alipayPay.getPayUrl(request);
    }

    @Override
    public boolean refund(RefundTrade refundTrade, PayMethod payMethod, int totalMoney) {
        AlipayConfig config = (AlipayConfig) payMethod.getRefundConfig();
        AlipayRequest request = new AlipayRequest().setConfig(config).setSignType(config.getSignType())
                                                   .setTradeNo(refundTrade.getTradeNo())
                                                   .setRefundAmount(refundTrade.getMoney())
                                                   .setRefundReason(refundTrade.getRefundReason())
                                                   .setOutRequestNo(refundTrade.getRefundNo());
        Map<String, String> result = alipayPay.refund(request);
        logger.info("orderNo: {}, alipay refund result: {}", refundTrade.getRefundNo(), result);
        if ("10000".equalsIgnoreCase(result.get("code")) && "Success".equalsIgnoreCase(result.get("msg"))) {
            refundTrade.setTransactionId(result.get("trade_no"));
            refundTrade.setRefundTime(
                    DateUtil.parseDateTime(result.get("gmt_refund_pay"), "yy-MM-dd HH:mm:ss").getMillis());
            refundTrade.setRefundStatus(RefundStatus.SUCCESS);
            refundTradeService.update(refundTrade, "transactionId", "refundTime", "refundStatus");
            return true;
        } else {
            refundTrade.setRefundStatus(RefundStatus.FAIL);
            refundTrade.setAttachInfo(result.get("sub_msg"));
            refundTradeService.update(refundTrade, "refundStatus", "attachInfo");
            return false;
        }
    }

    @Override
    public boolean remit(UserRewardCashOutTrade cashOutTrade, PayMethod payMethod, String realName, String operator) {
        throw new UnsupportedOperationException();
    }
}
