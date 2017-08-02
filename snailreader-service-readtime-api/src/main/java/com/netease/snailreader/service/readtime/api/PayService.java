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

    /**
     * 苹果iap回调验证
     *
     * @param receipt        iap凭证
     * @param userId         提交验证的用户id
     * @param clientPlatform 提交验证的客户端平台
     * @param deviceId       提交验证客户端设备id
     * @param ip             提交验证的客户端ip
     * @return 本次验证通过且生成时长订单的transactionIds
     */
    List<String> appleIapCallback(String receipt, long userId, String clientPlatform, String deviceId,
                                  String ip) throws Exception;

    /**
     * 苹果iap交易结束（已经结束掉的交易，客户端后续不会再上报凭证）
     *
     * @param userId         提交交易结束的用户id
     * @param transactionIds 需要结束的交易的transactionId
     */
    void appleIapFinish(long userId, Set<String> transactionIds);
}
