package com.netease.snailreader.service.readtime.impl.helper.pay.meizu;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.pay.meizu.IMeizuPayConfig;
import com.netease.snailreader.common.component.pay.meizu.MeizuPay;
import com.netease.snailreader.common.component.pay.meizu.MeizuPayRequest;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.entity.pay.Good;
import com.netease.snailreader.service.readtime.api.entity.pay.MallPayRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.entity.pay.RechargeGood;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
import com.netease.snailreader.service.readtime.impl.entity.RefundTrade;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardCashOutTrade;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayHelper;

/**
 * @author xuqiang
 */
@Service
public class MeizuPayHelper implements PayHelper {

    @Autowired
    private MeizuPay meizuPay;

    @Override
    public boolean support(PayMethod payMethod) {
        return payMethod.getPayPlatform() == PayPlatform.MEIZU;
    }

    @Override
    public Object getPayParams(PayTrade trade, Good good, String notifyUrl,
                               Map<String, String> extraMap) throws Exception {
        String attach = extraMap != null ? JacksonUtil.toString(extraMap) : "";
        long goodId = good instanceof RechargeGood ? ((RechargeGood) good).getRechargeGoodId()
                                                   : ((ReadTimeGood) good).getGoodId();
        double totalFee = trade.getTradeMoneyInCents() / 100.0;
        MeizuPayRequest request = new MeizuPayRequest().setConfig((IMeizuPayConfig) trade.getPayMethod().getPayConfig())
                                                       .setCreateTime(trade.getTradeTime())
                                                       .setTradeNo(trade.getPlatformTradeNo()).setBuyAmount(1)
                                                       .setPerPrice(totalFee).setTotalFee(totalFee)
                                                       .setProductId(String.valueOf((goodId)))
                                                       .setProductBody(MeizuPayConstants.GOODS_NAME)
                                                       .setProductName(MeizuPayConstants.GOODS_NAME).setAttach(attach);
        return meizuPay.getPayParams(request);
    }

    @Override
    public Object getPayParams(MallPayRequest payRequest, PayMethod payMethod) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getPayUrl(PayTrade trade, String notifyUrl, String returnUrl,
                            Map<String, String> extraMap) throws Exception {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean refund(RefundTrade refundTrade, PayMethod payMethod, int totalMoney) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remit(UserRewardCashOutTrade cashOutTrade, PayMethod payMethod, String realName, String operator) {
        throw new UnsupportedOperationException();
    }
}
