package com.netease.snailreader.service.readtime.impl.helper.pay;

import com.netease.snailreader.service.readtime.impl.entity.ReadTimeTrade;

/**
 * @author baizhichao
 */
public interface PayHelper {

    boolean support(String payMethod);

    Object getAppPayParams(ReadTimeTrade trade, String notifyUrl) throws Exception;
}
