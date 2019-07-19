package com.netease.snailreader.service.readtime.api;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.pay.ContractCallbackResult;
import com.netease.snailreader.service.readtime.api.entity.pay.IapReceiptInfo;
import com.netease.snailreader.service.readtime.api.entity.pay.PayCallbackResult;
import com.netease.snailreader.service.readtime.api.entity.pay.PayInfo;
import com.netease.snailreader.service.readtime.api.entity.pay.PayRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.PayUrlRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.entity.pay.RefundRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.WithholdInfo;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

/**
 * @author baizhichao
 */
@DubboService
public interface PayService {

    /**
     * 获取所有的时长商品（当前时间段有效），客户端需根据场景过滤
     *
     * @return 时长商品列表
     */
    List<ReadTimeGood> getGoods() throws ReadTimeServiceException;

    /**
     * 根据itunesId获取所有的时长商品（当前时间内有效）
     */
    List<ReadTimeGood> getGoods(String itunesId) throws ReadTimeServiceException;

    /**
     * 获取指定商品id的商品信息
     *
     * @param goodId 商品id
     * @return 商品信息
     */
    ReadTimeGood getGood(long goodId) throws ReadTimeServiceException;

    /**
     * 批量获取一组商品
     *
     * @param goodIds 商品id列表
     * @return 商品信息列表
     */
    Map<Long, ReadTimeGood> getGoodMap(Collection<Long> goodIds);

    /**
     * 创建订单并获取支付参数
     *
     * @param userId         下单用户id
     * @param good           商品信息
     * @param payMethod      支付方式
     * @param clientPlatform 发生的客户端平台
     * @param deviceId       发生的客户端设备id
     * @param ip             发生交易的ip
     * @param notifyUrl      支付结果回调地址
     * @param extraMap       额外的参数传递，如微信公众号支付的openId
     * @return 支付信息
     */
    PayInfo getPayParams(long userId, ReadTimeGood good, String payMethod, String clientPlatform, String deviceId,
                         String ip, String notifyUrl, Map<String, String> extraMap) throws ReadTimeServiceException;

    /**
     * 创建订单并获取支付链接
     *
     * @param userId         下单用户id
     * @param good           商品信息
     * @param payMethod      支付方式
     * @param clientPlatform 发生的客户端平台
     * @param deviceId       发生的客户端设备id
     * @param ip             发生交易的ip
     * @param notifyUrl      支付结果回调地址
     * @param extraMap       额外的参数传递
     * @return 支付信息
     */
    PayInfo getPayUrl(long userId, ReadTimeGood good, String payMethod, String clientPlatform, String deviceId,
                      String ip, String notifyUrl, String returnUrl,
                      Map<String, String> extraMap) throws ReadTimeServiceException;

    /**
     * 创建订单并获取支付参数
     *
     * @param userId         下单用户id
     * @param good           商品信息
     * @param payMethod      支付方式
     * @param clientPlatform 发生的客户端平台
     * @param deviceId       发生的客户端设备id
     * @param channelId      发送的客户端渠道id
     * @param ip             发生交易的ip
     * @param notifyUrl      支付结果回调地址
     * @param extraMap       额外的参数传递，如微信公众号支付的openId
     * @return 支付信息
     */
    PayInfo getPayParamsV2(long userId, ReadTimeGood good, String payMethod, String clientPlatform, String deviceId,
                           String channelId, String ip, String notifyUrl,
                           Map<String, String> extraMap) throws ReadTimeServiceException;

    /**
     * 创建订单并获取支付链接
     *
     * @param userId         下单用户id
     * @param good           商品信息
     * @param payMethod      支付方式
     * @param clientPlatform 发生的客户端平台
     * @param deviceId       发生的客户端设备id
     * @param channelId      发送的客户端渠道id
     * @param ip             发生交易的ip
     * @param notifyUrl      支付结果回调地址
     * @param extraMap       额外的参数传递
     * @return 支付信息
     */
    PayInfo getPayUrlV2(long userId, ReadTimeGood good, String payMethod, String clientPlatform, String deviceId,
                        String channelId, String ip, String notifyUrl, String returnUrl,
                        Map<String, String> extraMap) throws ReadTimeServiceException;

    /**
     * 创建订单并获取支付参数
     *
     * @return 支付信息
     */
    PayInfo getPayParamsV3(PayRequest request) throws ReadTimeServiceException;

    /**
     * 创建订单并获取支付链接信息
     *
     * @return 支付信息
     */
    PayInfo getPayUrlV3(PayUrlRequest request);

    /**
     * 支付回调
     *
     * @param callback    支付回调参数，微信传的是xml，其他平台传map
     * @param payPlatform 支付平台
     * @return 返回给支付平台的结果
     */
    PayCallbackResult payCallback(Object callback, String payPlatform) throws ReadTimeServiceException;

    /**
     * 签约回调
     *
     * @param callback 签约回调参数，微信传的是xml，其他平台传map
     * @param platform 签约平台
     * @return 返回给支付平台的结果
     */
    ContractCallbackResult contractCallback(Object callback, String platform) throws ReadTimeServiceException;

    /**
     * 苹果iap回调验证
     *
     * @param receipt        iap凭证
     * @param userId         提交验证的用户id
     * @param clientPlatform 提交验证的客户端平台
     * @param deviceId       提交验证客户端设备id
     * @param ip             提交验证的客户端ip
     * @return 凭证包含的transactionIds
     */
    List<String> appleIapCallback(String receipt, long userId, String clientPlatform, String deviceId,
                                  String ip) throws ReadTimeServiceException;

    /**
     * 苹果iap回调验证
     *
     * @param receipt        iap凭证
     * @param userId         提交验证的用户id
     * @param clientPlatform 提交验证的客户端平台
     * @param deviceId       提交验证客户端设备id
     * @param channelId      发送的客户端渠道id
     * @param ip             提交验证的客户端ip
     * @return 凭证包含的transactionIds
     */
    List<String> appleIapCallbackV2(String receipt, long userId, String clientPlatform, String deviceId,
                                    String channelId, String ip) throws ReadTimeServiceException;

    /**
     * 苹果iap回调验证
     *
     * @param receipt        iap凭证
     * @param userId         提交验证的用户id
     * @param clientPlatform 提交验证的客户端平台
     * @param deviceId       提交验证客户端设备id
     * @param channelId      发送的客户端渠道id
     * @param ip             提交验证的客户端ip
     * @return 凭证的相关信息
     */
    IapReceiptInfo appleIapCallbackV3(String receipt, long userId, String clientPlatform, String deviceId,
                                      String channelId, String ip) throws ReadTimeServiceException;

    /**
     * 苹果iap交易结束（已经结束掉的交易，客户端后续不会再上报凭证）
     *
     * @param userId         提交交易结束的用户id
     * @param transactionIds 需要结束的交易的transactionId
     */
    void appleIapFinish(long userId, Set<String> transactionIds) throws ReadTimeServiceException;

    /**
     * 苹果订阅类型回调，具体参考：https://developer.apple.com/library/content/documentation/NetworkingInternet/Conceptual/StoreKitGuide/Chapters/Subscriptions.html#//apple_ref/doc/uid/TP40008267-CH7-SW13 [Status Update Notifications]
     *
     * @param callback 苹果服务器的回调内容：json字符串
     */
    void appleIapNotify(String callback) throws ReadTimeServiceException;

    /**
     * @param receipt iap凭证
     * @return 凭证的相关信息
     */
    IapReceiptInfo getAppleIapInfo(String receipt) throws ReadTimeServiceException;

    /**
     * 获取苹果订阅类型过期时间
     *
     * @param userId 用户id
     */
    long getAppleIapExpireTime(long userId) throws ReadTimeServiceException;

    /**
     * 获取安卓自动续费信息
     *
     * @param userId 用户id
     */
    WithholdInfo getWithholdInfo(long userId) throws ReadTimeServiceException;

    /**
     * 订单退款表
     * <p>
     * 返回true时说明提交退款成功，不能代表退款成功(部分平台退款过程是异步的，需要回调确认)
     * 返回false时说明退款平台拒绝了退款请求（超过时间限制，退款数据错误等）
     */
    boolean refund(RefundRequest refundRequest);

    /**
     * 微信退款回调
     *
     * @param content 回调xml内容
     */
    String weixinpayRefundCallback(String content);
}
