package com.netease.snailreader.service.readtime.impl.helper.pay;

import java.util.Map;

import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeTrade;

/**
 * @author baizhichao
 */
public interface PayHelper {

    boolean support(PayMethod payMethod);

    Object getPayParams(ReadTimeTrade trade, String notifyUrl, Map<String, String> extraMap) throws Exception;

    String getPayUrl(ReadTimeTrade trade, String notifyUrl, String returnUrl, Map<String, String> extraMap) throws Exception;
}
