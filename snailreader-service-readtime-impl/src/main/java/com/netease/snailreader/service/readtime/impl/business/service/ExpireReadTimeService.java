package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.sql.OrderRule;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeType;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ExpireReadTimeMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadTimeMapper;
import com.netease.snailreader.service.readtime.impl.entity.ExpireReadTime;
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;

/**
 * 暂只支持客户端的时长业务
 *
 * @author baizhichao
 */
@Service
public class ExpireReadTimeService {

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(ExpireReadTimeService.class);

    private static final String NAMESPACE_EXPIRE_READ_TIME = "expireReadTime";

    @Autowired
    private NkvService nkvService;

    @Autowired
    private ExpireReadTimeMapper expireReadTimeMapper;

    @Autowired
    private ReadTimeMapper readTimeMapper;

    public void updateExpireReadTime(long userId, long newExpireReadTime) {
        if (newExpireReadTime < 0) {
            throw new IllegalArgumentException("newExpireReadTime < 0");
        }

        String platform = ClientPlatform.CLIENT.getStringValue();
        ExpireReadTime expireReadTime = getPlatformExpireReadTime(userId, false);
        if (expireReadTime == null) {
            expireReadTimeMapper.addExpireReadTime(userId, platform, newExpireReadTime);
        } else {
            long oldExpireReadTime = expireReadTime.getExpireTime();
            int count = expireReadTimeMapper
                    .updateExpireReadTime(userId, platform, oldExpireReadTime, newExpireReadTime);
            if (count != 1) {
                throw new IllegalStateException("update expire read time error, userId:" + userId);
            }
        }
        removeCache(userId);
    }

    public long getExpireReadTime(long userId, boolean useCache) {
        ExpireReadTime expireReadTime = getPlatformExpireReadTime(userId, useCache);
        return expireReadTime == null ? getDeadLineReadTime(userId) : expireReadTime.getExpireTime();
    }

    //FIXME 数据修复前兼容
    private long getDeadLineReadTime(long userId) {
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("UserId", userId).andEquals("Type", ReadTimeType.DEAD_LINE);
        sqlQuery.andIn("Platform", ClientPlatform.getAppClient());
        sqlQuery.order("EndTime", OrderRule.DESC);
        ReadTime readTime = readTimeMapper.getBySqlQuery(sqlQuery);
        return readTime == null ? 0 : readTime.getEndTime();
    }

    public Map<String, Long> getExpireReadTimeMap(long userId, boolean useCache) {
        Map<String, ExpireReadTime> expireReadTimeMap = getPlatformExpireReadTimeMap(userId, useCache);
        Map<String, Long> result = new HashMap<>();
        for (Map.Entry<String, ExpireReadTime> entry : expireReadTimeMap.entrySet()) {
            result.put(entry.getKey(), entry.getValue().getExpireTime());
        }
        return result;
    }

    public ExpireReadTime getPlatformExpireReadTime(long userId, boolean useCache) {
        String platform = ClientPlatform.CLIENT.getStringValue();
        return getPlatformExpireReadTimeMap(userId, useCache).get(platform);
    }

    @SuppressWarnings("unchecked")
    public Map<String, ExpireReadTime> getPlatformExpireReadTimeMap(long userId, boolean useCache) {
        if (!useCache) {
            return expireReadTimeMapper.getPlatformExpireReadTimeMap(userId);
        }

        String key = keyMaker.make(NAMESPACE_EXPIRE_READ_TIME, userId);
        Object obj = nkvService.get(key);
        if (obj instanceof Map) {
            return (Map<String, ExpireReadTime>) obj;
        }

        Map<String, ExpireReadTime> map = expireReadTimeMapper.getPlatformExpireReadTimeMap(userId);
        nkvService.set(key, map, DateConstants.SECONDS_FIVE_MINUTES);
        return map;
    }

    private void removeCache(long userId) {
        String key = keyMaker.make(NAMESPACE_EXPIRE_READ_TIME, userId);
        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
                return;
            }
        }
    }

    public Map<Long, Long> getExpireReadTimes(Collection<Long> userIds) {
        String platform = ClientPlatform.CLIENT.getStringValue();
        Map<Long, ExpireReadTime> map = expireReadTimeMapper.getUserExpireReadTimeMap(userIds, platform);
        Map<Long, Long> result = new HashMap<>(userIds.size());
        for (Long userId : userIds) {
            ExpireReadTime expireReadTime = map.get(userId);
            result.put(userId, expireReadTime == null ? 0 : expireReadTime.getExpireTime());
        }
        return result;
    }
}
