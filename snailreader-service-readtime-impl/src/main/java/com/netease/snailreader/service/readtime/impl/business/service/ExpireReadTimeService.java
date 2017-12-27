package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.cache.annotation.SingleCache;
import com.netease.snailreader.common.component.cache.annotation.SingleInvalidCache;
import com.netease.snailreader.common.component.concurrent.annotation.SyncExecute;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ExpireReadTimeMapper;
import com.netease.snailreader.service.readtime.impl.entity.ExpireReadTime;

/**
 * 暂只支持客户端的时长业务
 *
 * @author baizhichao
 */
@Service
public class ExpireReadTimeService {

    @Autowired
    private ExpireReadTimeMapper expireReadTimeMapper;

    @Autowired
    private Delegate delegate;

    @Service
    static class Delegate {

        private static final String NAMESPACE_EXPIRE_READ_TIME = "expireReadTime";

        @Autowired
        private ExpireReadTimeMapper expireReadTimeMapper;

        @SyncExecute(namespace = NAMESPACE_EXPIRE_READ_TIME,
                     key = "#userId",
                     condition = "#useCache",
                     expireMillis = 10000,
                     timeoutMillis = 2000)
        @SingleCache(namespace = NAMESPACE_EXPIRE_READ_TIME,
                     key = "#userId",
                     condition = "#useCache",
                     expireSeconds = DateConstants.SECONDS_FIVE_MINUTES)
        public Map<String, ExpireReadTime> getExpireReadTimeMap(long userId, boolean useCache) {
            return expireReadTimeMapper.getExpireReadTimeMap(userId);
        }

        @SyncExecute(namespace = NAMESPACE_EXPIRE_READ_TIME,
                     key = "#userId",
                     expireMillis = 10000,
                     timeoutMillis = 2000)
        @SingleInvalidCache(namespace = NAMESPACE_EXPIRE_READ_TIME, key = "#userId")
        public void removeCache(long userId) {
        }
    }

    /**
     * 不允许直接调用，{@link com.netease.snailreader.service.readtime.impl.business.facade.ReadTimeFacade#addDeadLineReadTime}
     */
    @Deprecated
    public void updateExpireReadTime(long userId, long newExpireTime, ExpireReadTime oldExpireReadTime) {
        if (newExpireTime < 0) {
            throw new IllegalArgumentException("newExpireReadTime < 0");
        }

        if (oldExpireReadTime == null) {
            String platform = ClientPlatform.CLIENT.getStringValue();
            expireReadTimeMapper.addExpireReadTime(userId, platform, newExpireTime);
        } else {
            String platform = oldExpireReadTime.getPlatform();
            long oldExpireTime = oldExpireReadTime.getExpireTime();
            int count = expireReadTimeMapper.updateExpireReadTime(userId, platform, oldExpireTime, newExpireTime);
            if (count != 1) {
                throw new IllegalStateException("update expire read time error, userId:" + userId);
            }
        }
        delegate.removeCache(userId);
    }

    public long getExpireTime(long userId, boolean useCache) {
        ExpireReadTime expireReadTime = getExpireReadTime(userId, useCache);
        return expireReadTime == null ? 0 : expireReadTime.getExpireTime();
    }

    public Map<String, Long> getExpireTimeMap(long userId, boolean useCache) {
        Map<String, ExpireReadTime> expireReadTimeMap = getExpireReadTimeMap(userId, useCache);
        Map<String, Long> result = new HashMap<>();
        for (Map.Entry<String, ExpireReadTime> entry : expireReadTimeMap.entrySet()) {
            result.put(entry.getKey(), entry.getValue().getExpireTime());
        }
        return result;
    }

    public ExpireReadTime getExpireReadTime(long userId, boolean useCache) {
        String platform = ClientPlatform.CLIENT.getStringValue();
        return getExpireReadTimeMap(userId, useCache).get(platform);
    }

    public Map<String, ExpireReadTime> getExpireReadTimeMap(long userId, boolean useCache) {
        return delegate.getExpireReadTimeMap(userId, useCache);
    }

    public Map<Long, Long> getExpireTimes(Collection<Long> userIds) {
        Map<Long, ExpireReadTime> map = getExpireReadTimes(userIds);
        Map<Long, Long> result = new HashMap<>(userIds.size());
        for (Long userId : userIds) {
            ExpireReadTime expireReadTime = map.get(userId);
            result.put(userId, expireReadTime == null ? 0 : expireReadTime.getExpireTime());
        }
        return result;
    }

    public Map<Long, ExpireReadTime> getExpireReadTimes(Collection<Long> userIds) {
        String platform = ClientPlatform.CLIENT.getStringValue();
        return expireReadTimeMapper.getExpireReadTimesMap(userIds, platform);
    }
}
