package com.netease.snailreader.service.readtime.impl.helper.pay.alipay;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.pay.alipay2.AlipayPay;
import com.netease.snailreader.common.component.pay.alipay2.IAlipayConfig;
import com.netease.snailreader.service.readtime.api.entity.pay.Good;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.entity.pay.RechargeGood;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdContractService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdGoodService;
import com.netease.snailreader.service.readtime.impl.constant.PayContract;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdContract;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdGood;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayHelper;

/**
 * @author baizhichao
 */
@Service
public class AlipayPayHelper implements PayHelper {

    @Autowired
    private AlipayPay alipayPay;

    @Autowired
    private UserWithholdContractService userWithholdContractService;

    @Autowired
    private UserWithholdGoodService userWithholdGoodService;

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
        IAlipayConfig config = (IAlipayConfig) trade.getPayMethod().getPayConfig();
        if (trade.isWithhold()) {
            config = AlipayConfig.APP_CONTRACT;
            UserWithholdContract contract = UserWithholdContract
                    .newInstance(trade.getUserId(), PayContract.Type.ALIPAY);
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
            return alipayPay
                    .getAppContractPayParams(config, goodsName, goodsName, tradeNo, contract.getId(), trade.getUserId(),
                                             moneyInCents, notifyUrl, AlipayConstants.CONTRACT_NOTIFY_URL);
        } else {
            return alipayPay.getAppPayParams(config, goodsName, goodsName, tradeNo, tradeTime, moneyInCents, notifyUrl,
                                             extraMap);
        }
    }

    @Override
    public String getPayUrl(PayTrade trade, String notifyUrl, String returnUrl,
                            Map<String, String> extraMap) throws Exception {
        String tradeNo = trade.getPlatformTradeNo();
        long tradeTime = trade.getTradeTime();
        int moneyInCents = trade.getTradeMoneyInCents();
        String goodsName = AlipayConstants.GOODS_NAME;
        IAlipayConfig config = (IAlipayConfig) trade.getPayMethod().getPayConfig();
        return alipayPay.getPayUrl(config, goodsName, goodsName, tradeNo, tradeTime, moneyInCents, returnUrl, notifyUrl,
                                   extraMap);
    }
}
