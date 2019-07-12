package com.netease.snailreader.service.readtime.impl.helper.pay;

import java.util.Map;

import com.netease.snailreader.service.readtime.api.entity.pay.Good;
import com.netease.snailreader.service.readtime.api.entity.pay.MallPayRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.PayRequest;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.entity.RefundTrade;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardCashOutTrade;

/**
 * @author baizhichao
 */
public interface PayHelper {

    boolean support(PayMethod payMethod);

    Object getPayParams(PayTrade trade, Good good, String notifyUrl, Map<String, String> extraMap) throws Exception;

    Object getPayParams(MallPayRequest payRequest, PayMethod payMethod) throws Exception;

    String getPayUrl(PayTrade trade, String notifyUrl, String returnUrl, Map<String, String> extraMap) throws Exception;

    boolean refund(RefundTrade refundTrade, PayMethod payMethod, int totalMoney);

    boolean remit(UserRewardCashOutTrade cashOutTrade, PayMethod payMethod, String realName, String operator);
}
