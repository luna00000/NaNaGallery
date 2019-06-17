package com.netease.snailreader.service.readtime.impl.helper.pay.weixin;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.pay.weixin.IWeixinpayConfig;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayPay;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayRequest;
import com.netease.snailreader.service.account.api.AccountService;
import com.netease.snailreader.service.readtime.api.entity.pay.Good;
import com.netease.snailreader.service.readtime.api.entity.pay.MallPayRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.impl.business.service.RefundTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.UserService;
import com.netease.snailreader.service.readtime.impl.business.service.reward.UserRewardCashOutTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdContractService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdGoodService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.PayContract;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.constant.RefundStatus;
import com.netease.snailreader.service.readtime.impl.constant.reward.CashOutStatus;
import com.netease.snailreader.service.readtime.impl.constant.reward.IdentityStatus;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
import com.netease.snailreader.service.readtime.impl.entity.RefundTrade;
import com.netease.snailreader.service.readtime.impl.entity.User;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardCashOutTrade;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdContract;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdGood;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayHelper;

/**
 * @author baizhichao
 */
@Service
public class WeixinpayPayHelper implements PayHelper {

    protected static final Logger logger = LoggerFactory.getLogger("PAY");

    @Autowired
    @Qualifier("weixinpayPay")
    private WeixinpayPay weixinpayPay;

    @Autowired
    @Qualifier("weixinpayPayMall")
    private WeixinpayPay weixinpayPayMall;

    @Autowired
    private UserService userService;

    @Autowired
    private UserWithholdContractService userWithholdContractService;

    @Autowired
    private UserWithholdGoodService userWithholdGoodService;

    @Autowired
    private RefundTradeService refundTradeService;

    @Autowired
    private UserRewardCashOutTradeService userRewardCashOutTradeService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private TransactionSupport transactionSupport;

    @Override
    public boolean support(PayMethod payMethod) {
        return payMethod.getPayPlatform() == PayPlatform.WEIXINPAY;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Object getPayParams(PayTrade trade, Good good, String notifyUrl,
                               Map<String, String> extraMap) throws Exception {
        IWeixinpayConfig config = (IWeixinpayConfig) trade.getPayMethod().getPayConfig();
        WeixinpayRequest request = new WeixinpayRequest().setConfig(config).setTradeNo(trade.getPlatformTradeNo())
                                                         .setMoneyInCents(trade.getTradeMoneyInCents())
                                                         .setUserIp(trade.getUserIp()).setBody(WeixinpayConstants.BODY)
                                                         .setNotifyUrl(notifyUrl).setExtraMap(extraMap);
        if (config.getPayType() == IWeixinpayConfig.PayType.APP) {
            if (good instanceof ReadTimeGood && ((ReadTimeGood) good).isWithhold()) {
                UserWithholdContract contract = UserWithholdContract
                        .newInstance(trade.getUserId(), PayContract.Type.WEIXIN);
                userWithholdContractService.addUserWithholdContract(contract);
                long goodId = ((ReadTimeGood) good).getGoodId();
                int days = ((ReadTimeGood) good).getDays();
                UserWithholdGood userWithholdGood = UserWithholdGood
                        .newInstance(contract.getId(), trade.getUserId(), goodId, days);
                userWithholdGoodService.addUserWithholdGood(userWithholdGood);
                User user = userService.getUser(trade.getUserId());
                WeixinpayRequest.ContractParam contractParam = new WeixinpayRequest.ContractParam()
                        .setNotifyUrl(WeixinpayConstants.CONTRACT_NOTIFY_URL)
                        .setContractCode(String.valueOf(contract.getId()))
                        .setRequestSerial(String.valueOf(contract.getId())).setPlanId(WeixinpayConfig.getPlanId(days))
                        .setDisplayAccount(user.getUserName());
                request.setContractParam(contractParam);
                return weixinpayPay.getAppContractPayParams(request);
            } else {
                return weixinpayPay.getAppPayParams(request);
            }
        } else if (config.getPayType() == IWeixinpayConfig.PayType.JSAPI) {
            String openId = extraMap.remove("openId");
            request.setOpenId(openId);
            return weixinpayPay.getJsapiParams(request);
        }
        throw new UnsupportedOperationException();
    }

    @Override
    public Object getPayParams(MallPayRequest payRequest, PayMethod payMethod) throws Exception {
        IWeixinpayConfig config = (IWeixinpayConfig) payMethod.getPayConfig();
        WeixinpayRequest request = new WeixinpayRequest().setConfig(config).setTradeNo(payRequest.getOrderNo())
                                                         .setMoneyInCents(payRequest.getMoneyInCents())
                                                         .setUserIp(payRequest.getUserIp())
                                                         .setBody(WeixinpayConstants.BODY)
                                                         .setNotifyUrl(payRequest.getNotifyUrl())
                                                         .setExtraMap(payRequest.getExtraMap());
        return weixinpayPay.getAppPayParams(request);
    }

    @Override
    public String getPayUrl(PayTrade trade, String notifyUrl, String returnUrl,
                            Map<String, String> extraMap) throws Exception {
        PayMethod payMethod = trade.getPayMethod();
        IWeixinpayConfig config = (IWeixinpayConfig) trade.getPayMethod().getPayConfig();
        WeixinpayRequest request = new WeixinpayRequest().setConfig(config).setTradeNo(trade.getPlatformTradeNo())
                                                         .setMoneyInCents(trade.getTradeMoneyInCents())
                                                         .setUserIp(trade.getUserIp()).setBody(WeixinpayConstants.BODY)
                                                         .setNotifyUrl(notifyUrl).setExtraMap(extraMap);
        if (payMethod == PayMethod.WEIXINPAY_NATIVE) {
            return weixinpayPay.getCodePayUrl(request);
        } else if (payMethod == PayMethod.WEIXINPAY_MWEB) {
            return weixinpayPay.getH5PayUrl(request);
        }
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean refund(RefundTrade refundTrade, PayMethod payMethod, int totalMoney) {
        IWeixinpayConfig config = (IWeixinpayConfig) payMethod.getPayConfig();
        WeixinpayRequest request = new WeixinpayRequest().setConfig(config).setBody("网易蜗牛读书订单退款")
                                                         .setTradeNo(refundTrade.getTradeNo())
                                                         .setRefundNo(refundTrade.getRefundNo())
                                                         .setNotifyUrl(WeixinpayConstants.REFUND_NOTIFY_URL)
                                                         .setMoneyInCents(totalMoney)
                                                         .setRefundFee(refundTrade.getMoney())
                                                         .setRefundDesc(refundTrade.getRefundReason());
        Map<String, String> result = payMethod == PayMethod.WEIXINPAY_SDK_MALL ? weixinpayPayMall.refund(request)
                                                                               : weixinpayPay.refund(request);
        logger.info("orderNo: {}, weixinpay refund result: {}", refundTrade.getRefundNo(), result);
        if ("OK".equalsIgnoreCase(result.get("return_msg")) && "SUCCESS".equalsIgnoreCase(result.get("result_code")) &&
            "SUCCESS".equalsIgnoreCase(result.get("return_code"))) {
            // 退款回调中更新状态
            return true;
        } else {
            refundTrade.setRefundStatus(RefundStatus.FAIL);
            refundTrade.setAttachInfo(result.get("err_code_des"));
            refundTradeService.update(refundTrade, "refundStatus", "attachInfo");
            return false;
        }
    }

    @Override
    public boolean remit(UserRewardCashOutTrade cashOutTrade, PayMethod payMethod, String realName, String operator) {
        IWeixinpayConfig config = (IWeixinpayConfig) payMethod.getPayConfig();
        WeixinpayRequest request = new WeixinpayRequest().setConfig(config).setTradeNo(cashOutTrade.getTradeNo())
                                                         .setOpenId(cashOutTrade.getOpenId()).setRealName(realName)
                                                         .setMoneyInCents(cashOutTrade.getMoney())
                                                         .setUserIp(cashOutTrade.getIp());
        Map<String, String> result = weixinpayPayMall.remit(request);
        logger.info("tradeNo: {}, weixinpay remit result: {}", cashOutTrade.getTradeNo(), result);
        if ("FAIL".equalsIgnoreCase(result.get("return_code"))) {
            //通信失败
            throw new IllegalArgumentException(result.get("return_msg"));
        }
        if ("FAIL".equalsIgnoreCase(result.get("result_code"))) {
            //业务处理失败，若为实名认证失败，更新提现状态与实名认证状态，否则抛异常
            if ("NAME_MISMATCH".equalsIgnoreCase(result.get("err_code"))) {
                cashOutTrade.setStatus(CashOutStatus.DENY);
                cashOutTrade.setOperator(operator);
                cashOutTrade.setRemark("姓名校验不通过");
                transactionSupport.doWithTransaction(() -> {
                    userRewardCashOutTradeService.updateCacheOut(cashOutTrade);
                    accountService.updateIdentityStatus(cashOutTrade.getUserId(), IdentityStatus.Fail.getIntValue());
                });
                return false;
            } else {
                throw new IllegalStateException(result.get("err_code_des"));
            }
        } else {
            //如果成功，更新提现状态，交易状态，更新余额。（通过消息队列+事务保证失败重试）
            Map<String, Object> param = new HashMap<>();
            param.put("id", cashOutTrade.getId());
            param.put("appId", ((IWeixinpayConfig) payMethod.getPayConfig()).getAppId());
            param.put("payTime", result.get("payment_time"));
            param.put("operator", operator);
            param.put("paymentNo", result.get("payment_no"));
            rabbitTemplate.convertAndSend(CommonConfig.MQ.DEFAULT_EXCHANGE, "reward.cash.out.success", param);
            return true;
        }
    }
}
