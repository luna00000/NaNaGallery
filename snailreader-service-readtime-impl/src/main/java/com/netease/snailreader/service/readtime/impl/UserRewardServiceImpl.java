package com.netease.snailreader.service.readtime.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.util.BeanUtil;
import com.netease.snailreader.service.readtime.api.UserRewardService;
import com.netease.snailreader.service.readtime.api.entity.reward.CashOutRequest;
import com.netease.snailreader.service.readtime.api.entity.reward.RewardRequest;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.facade.reward.UserRewardFacade;
import com.netease.snailreader.service.readtime.impl.business.service.reward.LocalUserRewardService;
import com.netease.snailreader.service.readtime.impl.business.service.reward.UserRewardCashOutTradeService;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardCashOutTrade;

@Service
public class UserRewardServiceImpl implements UserRewardService {

    @Autowired
    private LocalUserRewardService localUserRewardService;

    @Autowired
    private UserRewardFacade userRewardFacade;

    @Autowired
    private UserRewardCashOutTradeService userRewardCashOutTradeService;

    @Override
    public int getBalance(long userId) throws ReadTimeServiceException {
        return localUserRewardService.getBalance(userId, true);
    }

    @Override
    public boolean addShareReadReward(RewardRequest rewardRequest) {
        return userRewardFacade.addShareReadReward(rewardRequest);
    }

    @Override
    public boolean addBookReward(long userId, int dayTime) {
        return userRewardFacade.addBookReward(userId, dayTime);
    }

    @Override
    public int cashOutMoney(long userId) {
        return userRewardCashOutTradeService.cashOutMoney(userId);
    }

    @Override
    public int pendingMoney(long userId) {
        return userRewardCashOutTradeService.pendingMoney(userId);
    }

    @Override
    public void applyCashOut(CashOutRequest request) {
        UserRewardCashOutTrade trade = new UserRewardCashOutTrade();
        BeanUtil.copyProperties(trade, request);
        userRewardCashOutTradeService.insert(trade);
    }

    @Override
    public boolean passCashOut(long cashOutId, String realName, String operator) {
        return userRewardFacade.passCashOut(cashOutId, realName, operator);
    }
}
