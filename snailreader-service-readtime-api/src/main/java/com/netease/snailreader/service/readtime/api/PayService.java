package com.netease.snailreader.service.readtime.api;

import java.util.List;
import java.util.Set;

import com.netease.comic.commons.dubbo.annotation.DubboService;

/**
 * @author baizhichao
 */
@DubboService
public interface PayService {

    /**
     * 创建订单并获取支付参数
     *
     * @param userId         下单用户id
     * @param days           购买时长（天）
     * @param money          订单金额（分）
     * @param payMethod      支付方式
     * @param clientPlatform 发生的客户端平台
     * @param deviceId       发生的客户端设备id
     * @param ip             发生交易的ip
     * @param notifyUrl      支付结果回调地址
     * @return 支付参数
     */
    Object getAppPayParams(long userId, int days, int money, String payMethod, String clientPlatform, String deviceId,
                           String ip, String notifyUrl) throws Exception;

    /**
     * 支付回调
     *
     * @param callback    支付回调参数
     * @param payPlatform 支付平台
     * @return 返回给支付平台的结果
     */
    String payCallback(Object callback, String payPlatform);


    List<String> iapCallback(String receipt, long userId, String clientPlatform, String deviceId,
                             String ip) throws Exception;


    void iapFinish(long userId, Set<String> transactionIds);
}
