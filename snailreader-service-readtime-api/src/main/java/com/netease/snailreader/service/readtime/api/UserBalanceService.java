package com.netease.snailreader.service.readtime.api;

import java.util.List;
import java.util.Map;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.userBalance.UserBalanceRequest;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

/**
 * @author baizhichao
 */
@DubboService
public interface UserBalanceService {
    /**
     * 获取用户某一平台的余额信息
     *
     * @param userId   用户id
     * @param platform 平台信息
     * @return 余额
     */
    int getPlatformBalance(long userId, String platform) throws ReadTimeServiceException;

    /**
     * 获取用户的余额信息并根据平台分组
     *
     * @param userId 用户id
     * @return 该用户的平台跟余额的映射
     */
    Map<String, Integer> getPlatformBalanceMap(long userId) throws ReadTimeServiceException;

    /**
     * 用户余额迁移
     *
     * @param fromUserId 迁出的用户id
     * @param toUserId   迁入的用户id
     */
    void transferBalance(long fromUserId, long toUserId) throws ReadTimeServiceException;

    /**
     * 活动支付，不会校验重复购买，调用方需根据业务需要做校验及限制
     *
     * @param userId         参与活动的用户id
     * @param activityCode   参加的活动代号
     * @param deviceId       参与活动的设备id
     * @param extraInfo      活动记录的详细信息
     * @param relatedId      活动记录关联的id
     * @param payPlatform    支付的平台
     * @param payMoney       支付金额，传正值
     * @param payDescription 支付描述
     * @return 活动记录id
     */
    long activityPay(long userId, String activityCode, String deviceId, String extraInfo, String relatedId,
                     String payPlatform, int payMoney, String payDescription);

    /**
     * 活动支付，不会校验重复购买，调用方需根据业务需要做校验及限制
     *
     * @param userId         参与活动的用户id
     * @param activityCode   参加的活动代号
     * @param deviceId       参与活动的设备id
     * @param extraInfo      活动记录的详细信息
     * @param relatedId      活动记录关联的id
     * @param status         活动记录的状态
     * @param payPlatform    支付的平台
     * @param payMoney       支付金额，传正值
     * @param payDescription 支付描述
     * @return 活动记录id
     */
    long activityPayV2(long userId, String activityCode, String deviceId, String extraInfo, String relatedId,
                       int status, String payPlatform, int payMoney, String payDescription);

    /**
     * 批量活动支付（同一个事物），调用方根据业务需要做校验及限制
     *
     * @return 活动记录id列表
     */
    List<Long> activityPay(List<UserBalanceRequest> requests);

    /**
     * 修改余额，包含增加和减少
     *
     * @param userId      用户id
     * @param gainMoney   变化的金额（分）
     * @param gainWay     变化的类型
     * @param relatedId   关联id
     * @param description 描述
     * @param platform    平台
     * @param deviceId    设备id
     * @return 余额记录id
     */
    long changeBalance(long userId, int gainMoney, int gainWay, String relatedId, String description, String platform,
                       String deviceId);
}
