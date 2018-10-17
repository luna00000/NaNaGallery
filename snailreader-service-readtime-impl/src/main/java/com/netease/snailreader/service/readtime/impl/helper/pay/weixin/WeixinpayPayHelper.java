package com.netease.snailreader.service.readtime.impl.helper.pay.weixin;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.pay.weixin.IWeixinpayConfig;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayPay;
import com.netease.snailreader.service.readtime.api.entity.pay.Good;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.entity.pay.RechargeGood;
import com.netease.snailreader.service.readtime.impl.business.service.UserService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdContractService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdGoodService;
import com.netease.snailreader.service.readtime.impl.constant.PayContract;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
import com.netease.snailreader.service.readtime.impl.entity.User;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdContract;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdGood;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayHelper;

/**
 * @author baizhichao
 */
@Service
public class WeixinpayPayHelper implements PayHelper {

    @Autowired
    private WeixinpayPay weixinpayPay;

    @Autowired
    private UserService userService;

    @Autowired
    private UserWithholdContractService userWithholdContractService;

    @Autowired
    private UserWithholdGoodService userWithholdGoodService;

    @Override
    public boolean support(PayMethod payMethod) {
        return payMethod.getPayPlatform() == PayPlatform.WEIXINPAY;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Object getPayParams(PayTrade trade, Good good, String notifyUrl,
                               Map<String, String> extraMap) throws Exception {
        String tradeNo = trade.getPlatformTradeNo();
        int moneyInCents = trade.getTradeMoneyInCents();
        String ip = trade.getUserIp();
        String body = WeixinpayConstants.BODY;
        IWeixinpayConfig config = (IWeixinpayConfig) trade.getPayMethod().getPayConfig();
        if (config.getPayType() == IWeixinpayConfig.PayType.APP) {
            if (trade.isWithhold()) {
                UserWithholdContract contract = UserWithholdContract
                        .newInstance(trade.getUserId(), PayContract.Type.WEIXIN);
                userWithholdContractService.addUserWithholdContract(contract);
                long goodId;
                if (good instanceof ReadTimeGood) {
                    goodId = ((ReadTimeGood) good).getGoodId();
                } else {
                    goodId = ((RechargeGood) good).getRechargeGoodId();
                }
                UserWithholdGood userWithholdGood = UserWithholdGood
                        .newInstance(contract.getId(), trade.getUserId(), goodId);
                userWithholdGoodService.addUserWithholdGood(userWithholdGood);
                if (extraMap == null) {
                    extraMap = new HashMap<>();
                }
                User user = userService.getUser(trade.getUserId());
                extraMap.put("planId", WeixinpayConstants.PLAN_ID);
                extraMap.put("username", user.getUserName());
                extraMap.put("contractCode", String.valueOf(contract.getId()));
                extraMap.put("requestSerial", String.valueOf(contract.getId()));
                return weixinpayPay.getAppContractPayParams(config, tradeNo, moneyInCents, ip, body, notifyUrl,
                                                            WeixinpayConstants.CONTRACT_NOTIFY_URL, extraMap);
            } else {
                return weixinpayPay.getAppPayParams(config, tradeNo, moneyInCents, ip, body, notifyUrl, extraMap);
            }
        } else if (config.getPayType() == IWeixinpayConfig.PayType.JSAPI) {
            String openId = extraMap.remove("openId");
            return weixinpayPay.getJsapiParams(config, openId, tradeNo, moneyInCents, ip, body, notifyUrl, extraMap);
        }
        throw new UnsupportedOperationException();
    }

    @Override
    public String getPayUrl(PayTrade trade, String notifyUrl, String returnUrl,
                            Map<String, String> extraMap) throws Exception {
        PayMethod payMethod = trade.getPayMethod();
        String tradeNo = trade.getPlatformTradeNo();
        int moneyInCents = trade.getTradeMoneyInCents();
        String ip = trade.getUserIp();
        String body = WeixinpayConstants.BODY;
        IWeixinpayConfig config = (IWeixinpayConfig) trade.getPayMethod().getPayConfig();
        if (payMethod == PayMethod.WEIXINPAY_NATIVE) {
            return weixinpayPay.getCodePayUrl(config, tradeNo, moneyInCents, ip, body, notifyUrl, extraMap);
        } else if (payMethod == PayMethod.WEIXINPAY_MWEB) {
            return weixinpayPay.getH5PayUrl(config, tradeNo, moneyInCents, ip, body, notifyUrl, extraMap);
        }
        throw new UnsupportedOperationException();
    }
}
