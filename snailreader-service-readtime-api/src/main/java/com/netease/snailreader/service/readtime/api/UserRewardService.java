package com.netease.snailreader.service.readtime.api;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

@DubboService
public interface UserRewardService {

    /**
     * 获取用户分销收益余额
     *
     * @param userId 用户id
     * @return 分销收益余额
     */
    int getBalance(long userId) throws ReadTimeServiceException;
}
