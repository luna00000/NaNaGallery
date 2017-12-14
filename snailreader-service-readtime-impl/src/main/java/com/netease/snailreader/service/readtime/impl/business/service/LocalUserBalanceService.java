package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.CommonConstants;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserBalanceMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserBalanceRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.UserBalance;
import com.netease.snailreader.service.readtime.impl.entity.UserBalanceRecord;

/**
 * @author baizhichao
 */
@Service
public class LocalUserBalanceService {

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(LocalUserBalanceService.class);

    private static final String NAMESPACE_USER_BALANCE = "userBalance";

    @Autowired
    private NkvService nkvService;

    @Autowired
    private UserBalanceMapper userBalanceMapper;

    @Autowired
    private UserBalanceRecordMapper userBalanceRecordMapper;

    @Autowired
    private TransactionSupport transactionSupport;

    public void addUserBalance(final long userId, final int gainMoney, final int gainWay, final String relatedId,
                               final String description, final String platform, final String deviceId) {
        Map<String, UserBalance> userBalanceMap = getPlatformUserBalanceMap(userId, false);
        final UserBalance userBalance = userBalanceMap.get(platform);
        final int oldBalance = userBalance == null ? 0 : userBalance.getBalance();
        final int newBalance = oldBalance + gainMoney;
        if (newBalance < 0) {
            throw new IllegalStateException("new balance can not less than 0");
        }

        transactionSupport.doWithTransaction(new Runnable() {
            @Override
            public void run() {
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
                userBalanceRecordMapper.addRecord(record);
            }
        });

        removeUserBalanceCache(userId);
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
        Map<String, UserBalance> userBalanceMap = getPlatformUserBalanceMap(userId, useCache);
        UserBalance userBalance = userBalanceMap.get(platform);
        return userBalance == null ? 0 : userBalance.getBalance();
    }

    public UserBalance getPlatformUserBalance(long userId, String platform, boolean useCache) {
        return getPlatformUserBalanceMap(userId, useCache).get(platform);
    }

    @SuppressWarnings("unchecked")
    public Map<String, UserBalance> getPlatformUserBalanceMap(long userId, boolean useCache) {
        if (!useCache) {
            return userBalanceMapper.getPlatformUserBalanceMap(userId);
        }

        String key = keyMaker.make(NAMESPACE_USER_BALANCE, userId);
        Object obj = nkvService.get(key);
        if (obj instanceof Map) {
            return (Map<String, UserBalance>) obj;
        }

        Map<String, UserBalance> map = userBalanceMapper.getPlatformUserBalanceMap(userId);
        int cacheSeconds = CommonConstants.CURRENT_ENV.isDevMode() ? DateConstants.SECONDS_PER_MINUTE
                                                                   : DateConstants.SECONDS_FIVE_MINUTES;
        nkvService.set(key, map, cacheSeconds);
        return map;
    }

    private void removeUserBalanceCache(long userId) {
        String key = keyMaker.make(NAMESPACE_USER_BALANCE, userId);
        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
                return;
            }
        }
    }
}
