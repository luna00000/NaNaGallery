package com.netease.snailreader.service.readtime.impl;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.UserBalanceService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserBalanceService;

/**
 * @author baizhichao
 */
@Service
public class UserBalanceServiceImpl implements UserBalanceService {

    @Autowired
    private LocalUserBalanceService localUserBalanceService;

    @Override
    public int getPlatformBalance(long userId, String platform) throws ReadTimeServiceException {
        return localUserBalanceService.getPlatformBalance(userId, platform, true);
    }

    @Override
    public Map<String, Integer> getPlatformBalanceMap(long userId) throws ReadTimeServiceException {
        return localUserBalanceService.getPlatformBalanceMap(userId, true);
    }
}
