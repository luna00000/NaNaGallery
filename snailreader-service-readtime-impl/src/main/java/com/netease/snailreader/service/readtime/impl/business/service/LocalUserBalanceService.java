package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.cache.annotation.SingleCache;
import com.netease.snailreader.common.component.cache.annotation.SingleInvalidCache;
import com.netease.snailreader.common.component.concurrent.annotation.SyncOption;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserBalanceMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserBalanceRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.UserBalance;
import com.netease.snailreader.service.readtime.impl.entity.UserBalanceRecord;
import com.netease.snailreader.service.readtime.impl.util.PlatformUtil;

/**
 * @author baizhichao
 */
@Service
public class LocalUserBalanceService {

    @Autowired
    private UserBalanceMapper userBalanceMapper;

    @Autowired
    private UserBalanceRecordMapper userBalanceRecordMapper;

    @Autowired
    private Delegate delegate;

    @Service
    static class Delegate {

        private static final String NAMESPACE_USER_BALANCE = "userBalance";

        @Autowired
        private UserBalanceMapper userBalanceMapper;

        @SingleCache(namespace = NAMESPACE_USER_BALANCE,
                     key = "#userId",
                     condition = CommonConfig.SPEL.PRODUCT_MODE + " && " + "#useCache",
                     expireSeconds = DateConstants.SECONDS_FIVE_MINUTES,
                     syncOption = @SyncOption)
        public Map<String, UserBalance> getPlatformUserBalanceMap(long userId, boolean useCache) {
            return userBalanceMapper.getPlatformUserBalanceMap(userId);
        }

        @SingleInvalidCache(namespace = NAMESPACE_USER_BALANCE, key = "#userId", syncOption = @SyncOption)
        public void removeUserBalanceCache(long userId) {
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public long addUserBalance(long userId, int gainMoney, int gainWay, String relatedId, String description,
                               String platform, String deviceId) {
        return addUserBalance(userId, gainMoney, gainWay, relatedId, description, platform, deviceId, 0);
    }

    @Transactional(rollbackFor = Exception.class)
    public long addUserBalance(long userId, int gainMoney, int gainWay, String relatedId, String description,
                               String platform, String deviceId, long goodId) {
        platform = PlatformUtil.toTradePlatform(platform);

        Map<String, UserBalance> userBalanceMap = getPlatformUserBalanceMap(userId, false);
        UserBalance userBalance = userBalanceMap.get(platform);
        int oldBalance = userBalance == null ? 0 : userBalance.getBalance();
        int newBalance = oldBalance + gainMoney;
        if (newBalance < 0) {
            throw new IllegalStateException("new balance can not less than 0");
        }

        if (userBalance == null) {
            userBalanceMapper.addUserBalance(userId, platform, newBalance);
        } else {
            int count = userBalanceMapper.updateUserBalance(userId, platform, oldBalance, newBalance);
            if (count != 1) {
                throw new IllegalStateException("update user balance error");
            }
        }

        UserBalanceRecord record = new UserBalanceRecord();
        record.setUserId(userId);
        record.setPlatform(platform);
        record.setDeviceId(deviceId);
        record.setGainMoney(gainMoney);
        record.setGainWay(gainWay);
        record.setRelatedId(relatedId);
        record.setOldBalance(oldBalance);
        record.setNewBalance(newBalance);
        record.setCreateTime(System.currentTimeMillis());
        record.setDescription(description);
        record.setGoodId(goodId);
        userBalanceRecordMapper.addRecord(record);

        delegate.removeUserBalanceCache(userId);
        return record.getId();
    }

    public Map<String, Integer> getPlatformBalanceMap(long userId, boolean useCache) {
        Map<String, UserBalance> userBalanceMap = getPlatformUserBalanceMap(userId, useCache);
        Map<String, Integer> result = new HashMap<>(userBalanceMap.size());
        for (Map.Entry<String, UserBalance> entry : userBalanceMap.entrySet()) {
            result.put(entry.getKey(), entry.getValue().getBalance());
        }
        return result;
    }

    public int getPlatformBalance(long userId, String platform, boolean useCache) {
        platform = PlatformUtil.toTradePlatform(platform);

        Map<String, UserBalance> userBalanceMap = getPlatformUserBalanceMap(userId, useCache);
        UserBalance userBalance = userBalanceMap.get(platform);
        return userBalance == null ? 0 : userBalance.getBalance();
    }

    public UserBalance getPlatformUserBalance(long userId, String platform, boolean useCache) {
        platform = PlatformUtil.toTradePlatform(platform);

        return getPlatformUserBalanceMap(userId, useCache).get(platform);
    }

    public Map<String, UserBalance> getPlatformUserBalanceMap(long userId, boolean useCache) {
        return delegate.getPlatformUserBalanceMap(userId, useCache);
    }
}
