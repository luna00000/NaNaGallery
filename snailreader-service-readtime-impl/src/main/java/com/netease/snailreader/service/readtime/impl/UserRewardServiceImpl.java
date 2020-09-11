package com.netease.snailreader.service.readtime.impl;

import java.io.IOException;
import java.util.List;

import org.apache.dubbo.config.annotation.Service;
import org.springframework.beans.factory.annotation.Autowired;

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
    public boolean addRewards(List<RewardRequest> requests) {
        return userRewardFacade.addRewards(requests);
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
    public long applyCashOut(CashOutRequest request) {
        UserRewardCashOutTrade trade = new UserRewardCashOutTrade();
        BeanUtil.copyProperties(trade, request);
        userRewardCashOutTradeService.insert(trade);
        return trade.getId();
    }

    @Override
    public boolean passCashOut(long cashOutId, String realName, String operator) {
        return userRewardFacade.passCashOut(cashOutId, realName, operator);
    }

    @Override
    public boolean rejectCashOut(long cashOutId, String operator, String remark, String message) throws IOException {
        return userRewardFacade.rejectCashOut(cashOutId, operator, remark, message);
    }

    @Override
    public boolean passCheat(long id, String operator, String remark) {
        return userRewardFacade.passCheat(id, operator, remark);
    }

    @Override
    public void clearCheat(long id, String operator, String remark) {
        userRewardFacade.clearCheat(id, operator, remark);
    }

    @Override
    public boolean revertCheat(long id, String operator, String remark, String message) throws IOException {
        return userRewardFacade.revertCheat(id, operator, remark, message);
    }

    @Override
    public void keepCheat(long id, String operator, String remark, String message) throws IOException {
        userRewardFacade.keepCheat(id, operator, remark, message);
    }

    @Override
    public void settleCashOut(long cashOutId, String operator) {
        userRewardFacade.settleCashOut(cashOutId, operator);
    }
}
