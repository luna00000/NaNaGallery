package com.netease.snailreader.service.readtime.impl;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.util.BeanUtil;
import com.netease.snailreader.service.common.api.YunXinService;
import com.netease.snailreader.service.readtime.api.UserRewardService;
import com.netease.snailreader.service.readtime.api.entity.reward.CashOutRequest;
import com.netease.snailreader.service.readtime.api.entity.reward.RewardRequest;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.facade.reward.UserRewardFacade;
import com.netease.snailreader.service.readtime.impl.business.service.UserService;
import com.netease.snailreader.service.readtime.impl.business.service.reward.LocalUserRewardService;
import com.netease.snailreader.service.readtime.impl.business.service.reward.UserRewardCashOutTradeService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.reward.CashOutStatus;
import com.netease.snailreader.service.readtime.impl.entity.User;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardCashOutTrade;

@Service
public class UserRewardServiceImpl implements UserRewardService {

    @Autowired
    private LocalUserRewardService localUserRewardService;

    @Autowired
    private UserRewardFacade userRewardFacade;

    @Autowired
    private UserRewardCashOutTradeService userRewardCashOutTradeService;

    @Autowired
    private YunXinService yunXinService;

    @Autowired
    private UserService userService;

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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean rejectCashOut(long cashOutId, String operator, String remark, String message) throws IOException {
        UserRewardCashOutTrade trade = userRewardCashOutTradeService.getById(cashOutId);
        if (trade == null) {
            return false;
        }
        if (trade.getStatus() != CashOutStatus.PENDING) {
            return false;
        }
        trade.setStatus(CashOutStatus.DENY);
        trade.setOperator(operator);
        trade.setRemark(remark);
        userRewardCashOutTradeService.updateCacheOut(trade);
        User user = userService.getUser(trade.getUserId());
        yunXinService.sendMessage(CommonConfig.UserId.UUID_WXN, user.getUuid(), message);
        return true;
    }
}
