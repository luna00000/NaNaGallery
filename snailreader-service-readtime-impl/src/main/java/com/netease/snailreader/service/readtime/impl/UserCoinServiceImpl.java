package com.netease.snailreader.service.readtime.impl;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.UserCoinService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserCoinService;

/**
 * @author baizhichao
 */
@Service
public class UserCoinServiceImpl implements UserCoinService {

    @Autowired
    private LocalUserCoinService localUserCoinService;

    @Override
    public int getPlatformCoin(long userId, String platform) {
        return localUserCoinService.getPlatformCoin(userId, platform);
    }

    @Override
    public Map<String, Integer> getPlatformCoinMap(long userId) {
        return localUserCoinService.getPlatformCoinMap(userId);
    }
}
