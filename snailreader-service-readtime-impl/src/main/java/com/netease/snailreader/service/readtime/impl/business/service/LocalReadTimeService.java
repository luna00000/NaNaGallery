package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeGainWay;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeType;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadTimeMapper;
import com.netease.snailreader.service.readtime.impl.entity.KeyValueEntry;
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;

/**
 * @author baizhichao
 */
@Service
public class LocalReadTimeService {
    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(LocalReadTimeService.class);

    private static final String NAMESPACE_COUNTDOWN_READ_TIMES = "countDownReadTimes_v2";

    private static final String NAMESPACE_DEADLINE_READ_TIME = "deadLineReadTime_v3";

    @Autowired
    private ReadTimeMapper readTimeMapper;

    @Autowired
    private NkvService nkvService;

    public void addReadTime(ReadTime readTime) {
        readTimeMapper.addReadTime(readTime);

        long userId = readTime.getUserId();
        if (readTime.getType() == ReadTimeType.COUNT_DOWN) {
            removeCountDownReadTimeCache(userId, readTime.getStartTime());
        } else if (readTime.getType() == ReadTimeType.DEAD_LINE) {
            removeLatestDeadLineReadTimeCache(userId);
        }
    }

    public int getCountDownReadTimes(long userId, long time) {
        int dayTime = DateUtil.getIntDate(time);
        String key = keyMaker.make(NAMESPACE_COUNTDOWN_READ_TIMES, userId + "#" + dayTime);
        Object obj = nkvService.get(key);
        if (obj instanceof Integer) {
            return (int) obj;
        }

        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("UserId", userId).andEquals("Type", ReadTimeType.COUNT_DOWN);
        sqlQuery.andIn("Platform", ClientPlatform.getAppClient());
        sqlQuery.andLessThanEquals("StartTime", time).andGreaterThan("EndTime", time);
        Integer readTimes = readTimeMapper.sumReadTimesBySqlQuery(sqlQuery);
        if (readTimes == null) {
            readTimes = 0;
        }
        nkvService.set(key, readTimes, DateConstants.SECONDS_FIVE_MINUTES);
        return readTimes;
    }

    private void removeCountDownReadTimeCache(long userId, long time) {
        int dayTime = DateUtil.getIntDate(time);
        List<String> keys = new ArrayList<String>();
        keys.add(keyMaker.make(NAMESPACE_COUNTDOWN_READ_TIMES, userId + "#" + dayTime));
        for (int i = 0; i < 3; i++) {
            if (nkvService.removeMulti(keys)) {
                return;
            }
        }
    }

    public long getDeadLineReadTime(long userId, boolean useCache) {
        return getDeadLineReadTime(Collections.singleton(userId), useCache).get(userId);
    }

    public Map<Long, Long> getDeadLineReadTime(Collection<Long> userIds, boolean useCache) {
        Map<Long, Long> finalResultMap = new HashMap<>();
        Set<Long> remainUserIds = new HashSet<>(userIds);
        if (useCache) {
            List<String> keys = new ArrayList<>();
            for (Long userId : remainUserIds) {
                keys.add(keyMaker.make(NAMESPACE_DEADLINE_READ_TIME, userId));
            }
            for (Object obj : nkvService.getMulti(keys)) {
                if (obj instanceof Map.Entry) {
                    @SuppressWarnings("unchecked")
                    Map.Entry<Long, Long> entry = (Map.Entry<Long, Long>) obj;
                    finalResultMap.put(entry.getKey(), entry.getValue());
                }
            }
        }
        remainUserIds.removeAll(finalResultMap.keySet());

        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("Type", ReadTimeType.DEAD_LINE);
        sqlQuery.andIn("Platform", ClientPlatform.getAppClient());
        List<KeyValueEntry<Long, Long>> notCachedResults = readTimeMapper
                .maxEndTimeGroupByUser(sqlQuery, remainUserIds);
        for (Map.Entry<Long, Long> entry : notCachedResults) {
            finalResultMap.put(entry.getKey(), entry.getValue());
        }

        // 写入缓存，将未找到结果的置0返回
        for (Long userId : remainUserIds) {
            Long deadLineReadTime = finalResultMap.get(userId);
            if (deadLineReadTime == null) {
                deadLineReadTime = 0L;
                finalResultMap.put(userId, deadLineReadTime);
            }
            String key = keyMaker.make(NAMESPACE_DEADLINE_READ_TIME, userId);
            nkvService.set(key, deadLineReadTime, DateConstants.SECONDS_FIVE_MINUTES);
        }
        return finalResultMap;
    }

    private void removeLatestDeadLineReadTimeCache(long userId) {
        List<String> keys = new ArrayList<String>();
        keys.add(keyMaker.make(NAMESPACE_DEADLINE_READ_TIME, userId));
        for (int i = 0; i < 3; i++) {
            if (nkvService.removeMulti(keys)) {
                return;
            }
        }
    }

    public boolean alreadyGranted(long userId, ReadTimeGainWay gainWay) {
        String key = keyMaker.make("alreadyGranted", userId + "#" + gainWay);
        Boolean first = (Boolean) nkvService.get(key);
        if (first != null && first) {
            return true;
        }

        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("UserId", userId).andEquals("GainWay", gainWay);
        int count = countBySqlQuery(sqlQuery);
        if (count > 0) {
            nkvService.set(key, true, DateConstants.SECONDS_PER_HOUR);
            return true;
        }
        return false;
    }

    public List<ReadTime> getByPageQuery(SqlPageQuery sqlPageQuery) {
        return readTimeMapper.getByPageQuery(sqlPageQuery);
    }

    public int countBySqlQuery(SqlQuery sqlQuery) {
        return readTimeMapper.countBySqlQuery(sqlQuery);
    }

    public ReadTime getBySqlQuery(SqlQuery sqlQuery) {
        return readTimeMapper.getBySqlQuery(sqlQuery);
    }
}
