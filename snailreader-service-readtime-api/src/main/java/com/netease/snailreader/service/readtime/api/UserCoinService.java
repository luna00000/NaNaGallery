package com.netease.snailreader.service.readtime.api;

import java.util.Map;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

/**
 * @author baizhichao
 */
@DubboService
public interface UserCoinService {

    /**
     * 获取用户某一平台的蜗牛壳信息
     *
     * @param userId   用户id
     * @param platform 平台信息
     * @return 蜗牛壳数量
     */
    int getPlatformCoin(long userId, String platform) throws ReadTimeServiceException;

    /**
     * 获取用户的蜗牛壳信息并根据平台分组
     *
     * @param userId 用户id
     * @return 该用户的平台跟蜗牛壳的映射
     */
    Map<String, Integer> getPlatformCoinMap(long userId) throws ReadTimeServiceException;

    /**
     * 蜗牛壳兑换书籍
     *
     * @param userId    用户id
     * @param bookId    待兑换书籍
     * @param costCoins 使用蜗牛壳数
     * @param platform  客户端平台
     * @param deviceId  客户端设备id
     */
    void exchangeBook(long userId, long bookId, int costCoins, String platform,
                      String deviceId) throws ReadTimeServiceException;
}
