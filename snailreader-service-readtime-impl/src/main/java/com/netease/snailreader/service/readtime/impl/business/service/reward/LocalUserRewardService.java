package com.netease.snailreader.service.readtime.impl.business.service.reward;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.cache.annotation.SingleCache;
import com.netease.snailreader.common.component.concurrent.annotation.SyncOption;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.reward.UserRewardMapper;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserReward;

@Service
public class LocalUserRewardService {

    @Autowired
    private Delegate delegate;

    @Service
    static class Delegate {

        private static final String NAMESPACE_USER_REWARD = "userReward";

        @Autowired
        private UserRewardMapper userRewardMapper;

        @SingleCache(namespace = NAMESPACE_USER_REWARD,
                     key = "#userId",
                     condition = "#useCache",
                     expireSeconds = DateConstants.SECONDS_FIVE_MINUTES,
                     syncOption = @SyncOption)
        public int getBalance(long userId, boolean useCache) {
            SqlQuery sqlQuery = new SqlQuery().columns("money").whereEquals("userId", userId);
            UserReward userReward = userRewardMapper.partiallySelectOne(sqlQuery);
            return userReward == null ? 0 : userReward.getMoney();
        }
    }

    public int getBalance(long userId, boolean useCache) {
        return delegate.getBalance(userId, useCache);
    }
}
