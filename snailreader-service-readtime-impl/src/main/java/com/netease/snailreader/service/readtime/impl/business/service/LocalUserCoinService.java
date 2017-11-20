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
import com.netease.snailreader.service.readtime.impl.constant.UserCoinGainWay;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserCoinMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserCoinRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.UserCoin;
import com.netease.snailreader.service.readtime.impl.entity.UserCoinRecord;

/**
 * @author baizhichao
 */
@Service
public class LocalUserCoinService {

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(LocalUserCoinService.class);

    private static final String NAMESPACE_CONVERTED_TIMES = "convertedTimes";

    private static final String NAMESPACE_USER_COINS = "userCoins";

    @Autowired
    private NkvService nkvService;

    @Autowired
    private UserCoinMapper userCoinMapper;

    @Autowired
    private UserCoinRecordMapper userCoinRecordMapper;

    @Autowired
    private TransactionSupport transactionSupport;

    public void addUserCoins(final long userId, final int gainCoins, final int gainWay, final String relatedId,
                             final String platform, final String deviceId) {
        Map<String, UserCoin> coinMap = getPlatformUserCoinMap(userId, false);
        final UserCoin userCoin = coinMap.get(platform);
        final int oldCoins = userCoin == null ? 0 : userCoin.getCoins();
        final int newCoins = oldCoins + gainCoins;
        if (newCoins < 0) {
            throw new IllegalStateException("new coins can not less than 0");
        }

        transactionSupport.doWithTransaction(new Runnable() {
            @Override
            public void run() {
                if (userCoin == null) {
                    userCoinMapper.addUserCoin(userId, platform, newCoins);
                } else {
                    int count = userCoinMapper.updateUserCoin(userId, platform, oldCoins, newCoins);
                    if (count != 1) {
                        throw new IllegalStateException("update user coin error");
                    }
                }

                UserCoinRecord record = new UserCoinRecord();
                record.setUserId(userId);
                record.setPlatform(platform);
                record.setDeviceId(deviceId);
                record.setGainCoins(gainCoins);
                record.setGainWay(gainWay);
                record.setRelatedId(relatedId);
                record.setOldCoins(oldCoins);
                record.setNewCoins(newCoins);
                record.setCreateTime(System.currentTimeMillis());
                userCoinRecordMapper.addRecord(record);
            }
        });

        if (UserCoinGainWay.READ_TIME_CONVERT.is(gainWay)) {
            removeConvertedTimesCache(userId);
        }
        removeUserCoinsCache(userId);
    }

    /**
     * 获取由阅读时长转化过来的蜗牛壳所消耗的有效阅读时长
     */
    public int getConvertedTimes(long userId) {
        String key = keyMaker.make(NAMESPACE_CONVERTED_TIMES, userId);
        Object obj = nkvService.get(key);
        if (obj instanceof Integer) {
            return (int) obj;
        }

        Integer result = userCoinRecordMapper.getConvertedTimes(userId);
        result = result == null ? 0 : result;
        nkvService.set(key, result, DateConstants.SECONDS_TEN_MINUTES);
        return result;
    }

    private void removeConvertedTimesCache(long userId) {
        String key = keyMaker.make(NAMESPACE_CONVERTED_TIMES, userId);
        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
                return;
            }
        }
    }

    public Map<String, Integer> getPlatformCoinMap(long userId, boolean useCache) {
        Map<String, UserCoin> userCoinMap = getPlatformUserCoinMap(userId, useCache);
        Map<String, Integer> result = new HashMap<>(userCoinMap.size());
        for (Map.Entry<String, UserCoin> entry : userCoinMap.entrySet()) {
            result.put(entry.getKey(), entry.getValue().getCoins());
        }
        return result;
    }

    public int getPlatformCoin(long userId, String platform, boolean useCache) {
        Map<String, UserCoin> userCoinMap = getPlatformUserCoinMap(userId, useCache);
        UserCoin userCoin = userCoinMap.get(platform);
        return userCoin == null ? 0 : userCoin.getCoins();
    }

    public UserCoin getPlatformUserCoin(long userId, String platform, boolean useCache) {
        return getPlatformUserCoinMap(userId, useCache).get(platform);
    }

    @SuppressWarnings("unchecked")
    public Map<String, UserCoin> getPlatformUserCoinMap(long userId, boolean useCache) {
        if (!useCache) {
            return userCoinMapper.getPlatformUserCoinMap(userId);
        }

        String key = keyMaker.make(NAMESPACE_USER_COINS, userId);
        Object obj = nkvService.get(key);
        if (obj instanceof Map) {
            return (Map<String, UserCoin>) obj;
        }

        Map<String, UserCoin> map = userCoinMapper.getPlatformUserCoinMap(userId);
        int cacheSeconds = CommonConstants.CURRENT_ENV.isDevMode() ? DateConstants.SECONDS_PER_MINUTE
                                                                   : DateConstants.SECONDS_FIVE_MINUTES;
        nkvService.set(key, map, cacheSeconds);
        return map;
    }

    private void removeUserCoinsCache(long userId) {
        String key = keyMaker.make(NAMESPACE_USER_COINS, userId);
        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
                return;
            }
        }
    }
}
