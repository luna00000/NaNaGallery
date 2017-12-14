package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.HashMap;
import java.util.List;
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

    private static final String NAMESPACE_USER_COINS = "userCoins_v2";

    @Autowired
    private NkvService nkvService;

    @Autowired
    private UserCoinMapper userCoinMapper;

    @Autowired
    private UserCoinRecordMapper userCoinRecordMapper;

    @Autowired
    private TransactionSupport transactionSupport;

    public void addUserCoins(final long userId, final String platform, final int coinType, final int gainCoins,
                             final int gainWay, final String relatedId, final String deviceId) {
        Map<Integer, UserCoin> userCoinMap = getPlatformUserCoinMap(userId, platform, false);
        final UserCoin userCoin = userCoinMap.get(coinType);
        final int oldCoins = userCoin == null ? 0 : userCoin.getCoins();
        final int newCoins = oldCoins + gainCoins;
        if (newCoins < 0) {
            throw new IllegalStateException("new coins can not less than 0");
        }

        transactionSupport.doWithTransaction(new Runnable() {
            @Override
            public void run() {
                if (userCoin == null) {
                    userCoinMapper.addUserCoin(userId, platform, coinType, newCoins);
                } else {
                    int count = userCoinMapper.updateUserCoin(userId, platform, coinType, oldCoins, newCoins);
                    if (count != 1) {
                        throw new IllegalStateException("update user coin error");
                    }
                }

                UserCoinRecord record = new UserCoinRecord();
                record.setUserId(userId);
                record.setPlatform(platform);
                record.setCoinType(coinType);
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
        Map<String, Map<Integer, UserCoin>> map = getUserCoinMapByPlatformType(userId, useCache);
        Map<String, Integer> result = new HashMap<>();
        for (Map.Entry<String, Map<Integer, UserCoin>> entry : map.entrySet()) {
            result.put(entry.getKey(), sumCoins(entry.getValue()));
        }
        return result;
    }

    public int getPlatformCoin(long userId, String platform, boolean useCache) {
        Map<Integer, UserCoin> userCoinMap = getPlatformUserCoinMap(userId, platform, useCache);
        return sumCoins(userCoinMap);
    }

    private int sumCoins(Map<Integer, UserCoin> userCoinMap) {
        int result = 0;
        for (UserCoin userCoin : userCoinMap.values()) {
            result += userCoin.getCoins();
        }
        return result;
    }

    public Map<Integer, UserCoin> getPlatformUserCoinMap(long userId, String platform, boolean useCache) {
        Map<Integer, UserCoin> userCoinMap = getUserCoinMapByPlatformType(userId, useCache).get(platform);
        if (userCoinMap == null) {
            userCoinMap = new HashMap<>();
        }
        return userCoinMap;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Map<Integer, UserCoin>> getUserCoinMapByPlatformType(long userId, boolean useCache) {
        if (!useCache) {
            return getUserCoinMapByPlatformTypeInternal(userId);
        }

        String key = keyMaker.make(NAMESPACE_USER_COINS, userId);
        Object obj = nkvService.get(key);
        if (obj instanceof Map) {
            return (Map<String, Map<Integer, UserCoin>>) obj;
        }

        Map<String, Map<Integer, UserCoin>> map = getUserCoinMapByPlatformTypeInternal(userId);
        int cacheSeconds = CommonConstants.CURRENT_ENV.isDevMode() ? DateConstants.SECONDS_PER_MINUTE
                                                                   : DateConstants.SECONDS_FIVE_MINUTES;
        nkvService.set(key, map, cacheSeconds);
        return map;
    }

    private Map<String, Map<Integer, UserCoin>> getUserCoinMapByPlatformTypeInternal(long userId) {
        List<UserCoin> userCoins = userCoinMapper.getUserCoins(userId);
        Map<String, Map<Integer, UserCoin>> result = new HashMap<>();
        for (UserCoin userCoin : userCoins) {
            Map<Integer, UserCoin> typeCoinMap = result.get(userCoin.getPlatform());
            if (typeCoinMap == null) {
                typeCoinMap = new HashMap<>();
                result.put(userCoin.getPlatform(), typeCoinMap);
            }
            typeCoinMap.put(userCoin.getCoinType(), userCoin);
        }
        return result;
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
