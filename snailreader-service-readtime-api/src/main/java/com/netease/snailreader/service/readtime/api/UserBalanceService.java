package com.netease.snailreader.service.readtime.api;

import java.util.Map;

import com.netease.comic.commons.dubbo.annotation.DubboService;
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
}
