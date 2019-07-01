package com.netease.snailreader.service.readtime.impl.helper.pay.oppo;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.pay.oppo.OppoPay;
import com.netease.snailreader.common.component.pay.oppo.OppoPayRequest;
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
 * @since 2019-05-20
 */
@Service
public class OppoPayHelper implements PayHelper {

    @Autowired
    private OppoPay oppoPay;

    @Override
    public boolean support(PayMethod payMethod) {
        return payMethod.getPayPlatform() == PayPlatform.OPPO;
    }

    @Override
    public Object getPayParams(PayTrade trade, Good good, String notifyUrl,
                               Map<String, String> extraMap) throws Exception {
        long goodId = good instanceof RechargeGood ? ((RechargeGood) good).getRechargeGoodId()
                                                   : ((ReadTimeGood) good).getGoodId();
        String attach = extraMap != null ? JacksonUtil.toString(extraMap) : String.valueOf(goodId);
        OppoPayRequest request = new OppoPayRequest().setTradeNo(trade.getPlatformTradeNo())
                                                     .setProductName(OppoPayConstants.GOODS_NAME)
                                                     .setProductDesc(OppoPayConstants.GOODS_NAME)
                                                     .setTotalMoney(trade.getTradeMoneyInCents())
                                                     .setCallbackUrl(OppoPayConstants.NOTIFY_URL).setAttach(attach)
                                                     .setSetUserCachedChannel(false);
        return oppoPay.getPayParams(request);
    }

    @Override
    public Object getPayParams(MallPayRequest payRequest, PayMethod payMethod) throws Exception {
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
