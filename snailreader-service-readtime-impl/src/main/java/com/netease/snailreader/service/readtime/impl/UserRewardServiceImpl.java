package com.netease.snailreader.service.readtime.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.UserRewardService;
import com.netease.snailreader.service.readtime.api.entity.reward.RewardRequest;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.facade.reward.UserRewardFacade;
import com.netease.snailreader.service.readtime.impl.business.service.reward.LocalUserRewardService;

@Service
public class UserRewardServiceImpl implements UserRewardService {

    @Autowired
    private LocalUserRewardService localUserRewardService;

    @Autowired
    private UserRewardFacade userRewardFacade;

    @Override
    public int getBalance(long userId) throws ReadTimeServiceException {
        return localUserRewardService.getBalance(userId, true);
    }

    @Override
    public boolean addShareReadReward(RewardRequest rewardRequest) {
        return userRewardFacade.addShareReadReward(rewardRequest);
    }
}
