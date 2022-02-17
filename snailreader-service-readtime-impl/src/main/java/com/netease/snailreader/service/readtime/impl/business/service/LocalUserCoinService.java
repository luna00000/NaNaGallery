package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.cache.annotation.SingleCache;
import com.netease.snailreader.common.component.cache.annotation.SingleInvalidCache;
import com.netease.snailreader.common.component.concurrent.annotation.SyncOption;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinGainWay;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserCoinMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserCoinRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.UserCoin;
import com.netease.snailreader.service.readtime.impl.entity.UserCoinRecord;
import com.netease.snailreader.service.readtime.impl.util.PlatformUtil;

/**
 * @author baizhichao
 */
@Service
public class LocalUserCoinService {

    @Autowired
    private UserCoinMapper userCoinMapper;

    @Autowired
    private UserCoinRecordMapper userCoinRecordMapper;

    @Autowired
    private Delegate delegate;

    @Service
    static class Delegate {

        private static final String NAMESPACE_CONVERTED_TIMES = "convertedTimes";

        private static final String NAMESPACE_WEEK_CONVERTED_TIMES = "weekConvertedTimes";

        private static final String NAMESPACE_USER_COINS = "userCoins_v2";

        @Autowired
        private UserCoinMapper userCoinMapper;

        @Autowired
        private UserCoinRecordMapper userCoinRecordMapper;

        @SingleCache(namespace = NAMESPACE_CONVERTED_TIMES,
                     key = "#userId",
                     expireSeconds = DateConstants.SECONDS_FIVE_MINUTES,
                     syncOption = @SyncOption)
        public int getConvertedTimes(long userId) {
            Integer result = userCoinRecordMapper.getConvertedTimes(userId);
            return result == null ? 0 : result;
        }

        @SingleInvalidCache(namespace = NAMESPACE_CONVERTED_TIMES, key = "#userId", syncOption = @SyncOption)
        public void removeConvertedTimesCache(long userId) {
        }

        @SingleCache(namespace = NAMESPACE_WEEK_CONVERTED_TIMES,
                     key = "#userId + '#' + #fromTime + '#' + #toTime",
                     expireSeconds = DateConstants.SECONDS_FIVE_MINUTES,
                     syncOption = @SyncOption)
        public int getWeekConvertedTimes(long userId, long fromTime, long toTime) {
            Integer result = userCoinRecordMapper.getConvertedTimesByRange(userId, fromTime, toTime);
            return result == null ? 0 : result;
        }

        @SingleInvalidCache(namespace = NAMESPACE_WEEK_CONVERTED_TIMES,
                            key = "#userId + '#' + #fromTime + '#' + #toTime",
                            syncOption = @SyncOption)
        public void removeWeekConvertedTimesCache(long userId, long fromTime, long toTime) {
        }

        @SingleCache(namespace = NAMESPACE_USER_COINS,
                     key = "#userId",
                     condition = "#useCache",
                     expireSeconds = DateConstants.SECONDS_FIVE_MINUTES,
                     syncOption = @SyncOption)
        public Map<String, Map<Integer, UserCoin>> getUserCoinMapByPlatformType(long userId, boolean useCache) {
            List<UserCoin> userCoins = userCoinMapper.getUserCoins(userId);
            Map<String, Map<Integer, UserCoin>> result = new HashMap<>();
            for (UserCoin userCoin : userCoins) {
                Map<Integer, UserCoin> typeCoinMap = result.computeIfAbsent(userCoin.getPlatform(),
                                                                            k -> new HashMap<>());
                typeCoinMap.put(userCoin.getCoinType(), userCoin);
            }
            return result;
        }

        @SingleInvalidCache(namespace = NAMESPACE_USER_COINS, key = "#userId", syncOption = @SyncOption)
        public void removeUserCoinsCache(long userId) {
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void addUserCoins(long userId, String platform, int coinType, int gainCoins, int gainWay, String relatedId,
                             String deviceId) {
        platform = PlatformUtil.toTradePlatform(platform);

        Map<Integer, UserCoin> userCoinMap = getPlatformUserCoinMap(userId, platform, false);
        UserCoin userCoin = userCoinMap.get(coinType);
        int oldCoins = userCoin == null ? 0 : userCoin.getCoins();
        int newCoins = oldCoins + gainCoins;
        if (newCoins < 0) {
            throw new IllegalStateException("new coins can not less than 0, userId:" + userId);
        }

        if (userCoin == null) {
            userCoinMapper.addUserCoin(userId, platform, coinType, newCoins);
        } else {
            int count = userCoinMapper.updateUserCoin(userId, platform, coinType, oldCoins, newCoins);
            if (count != 1) {
                throw new IllegalStateException("update user coin error, userId:" + userId);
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
        long now = System.currentTimeMillis();
        record.setCreateTime(now);
        userCoinRecordMapper.addRecord(record);

        if (UserCoinGainWay.READ_TIME_CONVERT.is(gainWay)) {
            delegate.removeConvertedTimesCache(userId);
            long fromTime = new DateTime(now).withDayOfWeek(1).withMillisOfDay(0).getMillis();
            long toTime = fromTime + DateConstants.MILLS_PER_DAY * 7;
            delegate.removeWeekConvertedTimesCache(userId, fromTime, toTime);
        }
        delegate.removeUserCoinsCache(userId);
    }

    public int getWeekConvertedTimes(long userId, long now) {
        long fromTime = new DateTime(now).withDayOfWeek(1).withMillisOfDay(0).getMillis();
        long toTime = fromTime + DateConstants.MILLS_PER_DAY * 7;
        return delegate.getWeekConvertedTimes(userId, fromTime, toTime);
    }

    /**
     * 获取由阅读时长转化过来的蜗牛壳所消耗的有效阅读时长
     */
    public int getConvertedTimes(long userId) {
        return delegate.getConvertedTimes(userId);
    }

    public Map<String, Map<Integer, UserCoin>> getUserCoinMap(long userId, boolean useCache) {
        return delegate.getUserCoinMapByPlatformType(userId, useCache);
    }

    public Map<String, Integer> getPlatformCoinMap(long userId, boolean useCache) {
        Map<String, Map<Integer, UserCoin>> map = getUserCoinMap(userId, useCache);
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
        if (platform == null) {
            return new HashMap<>();
        }
        platform = PlatformUtil.toTradePlatform(platform);

        Map<Integer, UserCoin> userCoinMap = getUserCoinMap(userId, useCache).get(platform);
        if (userCoinMap == null) {
            userCoinMap = new HashMap<>();
        }
        return userCoinMap;
    }

    public int countRecord(SqlQuery sqlQuery) {
        return userCoinRecordMapper.count(sqlQuery);
    }

    //不包含永不过期的蜗牛壳
    public int getLeftFreeCoins(long userId, String platform, long beforeTime) {
        platform = PlatformUtil.toTradePlatform(platform);
        Integer inCoins = userCoinRecordMapper.sumInFreeCoins(userId, platform, beforeTime);
        if (inCoins == null) {
            inCoins = 0;
        }
        Integer outCoins = userCoinRecordMapper.sumOutFreeCoins(userId, platform, System.currentTimeMillis());
        if (outCoins == null) {
            outCoins = 0;
        }
        return Math.max(0, inCoins + outCoins);
    }

    public List<UserCoin> getByPageQuery(SqlPageQuery sqlPageQuery) {
        return userCoinMapper.selectList(sqlPageQuery);
    }
}
