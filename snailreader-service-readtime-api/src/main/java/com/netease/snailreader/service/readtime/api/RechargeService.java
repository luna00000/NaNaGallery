package com.netease.snailreader.service.readtime.api;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.pay.PayInfo;
import com.netease.snailreader.service.readtime.api.entity.pay.RechargeGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

/**
 * @author baizhichao
 */
@DubboService
public interface RechargeService {

    /**
     * 获取所有的充值商品（当前时间段有效），客户端需根据场景过滤
     *
     * @return 充值商品列表
     */
    List<RechargeGood> getGoods() throws ReadTimeServiceException;

    /**
     * 获取指定商品id的商品信息
     *
     * @param goodId 商品id
     * @return 商品信息
     */
    RechargeGood getGood(long goodId) throws ReadTimeServiceException;
    
    /**
     * 获取商品列表信息
     * @param goodIds 商品id列表
     * @return 商品信息列表
     */
    Map<Long, RechargeGood> getGoodMap(Collection<Long> goodIds);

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
    PayInfo getPayParams(long userId, RechargeGood good, String payMethod, String clientPlatform, String deviceId,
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
    PayInfo getPayUrl(long userId, RechargeGood good, String payMethod, String clientPlatform, String deviceId,
                      String channelId, String ip, String notifyUrl, String returnUrl,
                      Map<String, String> extraMap) throws ReadTimeServiceException;

    /**
     * @param refundId   待退款的退款记录id
     * @param rechargeId 退款对应的充值订单id
     * @param userId     退款订单对应的用户id
     */
    void confirmRefund(long refundId, long rechargeId, long userId) throws ReadTimeServiceException;
}
