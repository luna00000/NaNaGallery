package com.netease.snailreader.service.readtime.api;

import java.util.Map;

import com.netease.comic.commons.dubbo.annotation.DubboService;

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
    int getPlatformCoin(long userId, String platform);

    /**
     * 获取用户的蜗牛壳信息并根据平台分组
     *
     * @param userId 用户id
     * @return 该用户的平台跟蜗牛壳的映射
     */
    Map<String, Integer> getPlatformCoinMap(long userId);
}
