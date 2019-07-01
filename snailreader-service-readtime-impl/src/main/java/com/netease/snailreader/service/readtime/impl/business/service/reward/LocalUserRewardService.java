package com.netease.snailreader.service.readtime.impl.business.service.reward;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.cache.annotation.SingleCache;
import com.netease.snailreader.common.component.cache.annotation.SingleInvalidCache;
import com.netease.snailreader.common.component.concurrent.annotation.SyncOption;
import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.reward.UserRewardGainWay;
import com.netease.snailreader.service.readtime.impl.dao.mapper.reward.UserRewardBalanceRecordMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.reward.UserRewardMapper;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserReward;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardBalanceRecord;

@Service
public class LocalUserRewardService {

    private static final SqlInsert INSERT_REWARD = new SqlInsert()
            .mappingAllFields(UserReward.class, "id", "createTime").mappingLiteral("id", "seq")
            .mappingLiteral("createTime", "UNIX_TIMESTAMP()*1000");

    private static final SqlInsert INSERT_RECORD = new SqlInsert()
            .mappingAllFields(UserRewardBalanceRecord.class, "id", "createTime").mappingLiteral("id", "seq")
            .mappingLiteral("createTime", "UNIX_TIMESTAMP()*1000");

    @Autowired
    private UserRewardMapper userRewardMapper;

    @Autowired
    private UserRewardBalanceRecordMapper userRewardBalanceRecordMapper;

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
        public UserReward getBalance(long userId, boolean useCache) {
            SqlQuery sqlQuery = new SqlQuery().columns("money").whereEquals("userId", userId);
            return userRewardMapper.partiallySelectOne(sqlQuery);
        }

        @SingleInvalidCache(namespace = NAMESPACE_USER_REWARD, key = "#userId", syncOption = @SyncOption)
        public void removeUserRewardCache(long userId) {
        }
    }

    public int getBalance(long userId, boolean useCache) {
        UserReward reward = delegate.getBalance(userId, useCache);
        return reward == null ? 0 : reward.getMoney();
    }

    @Transactional(rollbackFor = Exception.class)
    public void addRewardBalance(long userId, int gainMoney, UserRewardGainWay gainWay, String relatedId) {
        UserReward reward = delegate.getBalance(userId, false);
        int oldMoney = reward == null ? 0 : reward.getMoney();
        int newMoney = oldMoney + gainMoney;
        if (newMoney < 0) {
            throw new IllegalStateException("new money can not less than 0");
        }
        if (reward == null) {
            reward = new UserReward();
            reward.setUserId(userId);
            reward.setMoney(gainMoney);
            userRewardMapper.insertOne(INSERT_REWARD, reward);
        } else {
            SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("money", newMoney).whereEquals("userId", userId)
                                                 .andEquals("money", oldMoney);
            int count = userRewardMapper.update(sqlUpdate, null);
            if (count != 1) {
                throw new IllegalStateException("update reward money error");
            }
        }
        //添加余额变更记录
        UserRewardBalanceRecord record = new UserRewardBalanceRecord();
        record.setUserId(userId);
        record.setGainMoney(gainMoney);
        record.setGainWay(gainWay);
        record.setRelatedId(relatedId);
        record.setNewMoney(newMoney);
        record.setOldMoney(oldMoney);
        userRewardBalanceRecordMapper.insertOne(INSERT_RECORD, record);
        delegate.removeUserRewardCache(userId);
    }
}
