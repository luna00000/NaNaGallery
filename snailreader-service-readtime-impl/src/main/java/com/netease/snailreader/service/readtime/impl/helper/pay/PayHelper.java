package com.netease.snailreader.service.readtime.impl.helper.pay;

import java.util.Map;

import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.entity.PayTrade;

/**
 * @author baizhichao
 */
public interface PayHelper {

    boolean support(PayMethod payMethod);

    Object getPayParams(PayTrade trade, String notifyUrl, Map<String, String> extraMap) throws Exception;

    String getPayUrl(PayTrade trade, String notifyUrl, String returnUrl, Map<String, String> extraMap) throws Exception;
}
