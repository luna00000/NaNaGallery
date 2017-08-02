package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.OrderRule;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.CollectionUtil;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeGainWay;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeType;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadTimeMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;

/**
 * @author baizhichao
 */
@Service
public class LocalReadTimeService {
    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(LocalReadTimeService.class);

    private static final String NAMESPACE_COUNTDOWN_READ_TIMES = "countDownReadTimes_v2";

    private static final String NAMESPACE_DEADLINE_READ_TIME = "deadLineReadTime_v2";

    private static final String NAMESPACE_LATEST_DEADLINE_READ_TIME = "latestDeadLineReadTime_v2";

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
            removeDeadLineReadTime(userId, readTime.getStartTime());
        }
    }

    public int sumCountDownReadTimes(long userId, long time) {
        int dayTime = DateUtil.getIntDate(time);
        String key = keyMaker.make(NAMESPACE_COUNTDOWN_READ_TIMES, userId + "#" + dayTime);
        Object obj = nkvService.get(key);
        if (obj instanceof Integer) {
            return (int) obj;
        }

        Set<ClientPlatform> platforms = CollectionUtil
                .createSet(ClientPlatform.ANDROID, ClientPlatform.IPHONE, ClientPlatform.CLIENT);
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("UserId", userId).andEquals("Type", ReadTimeType.COUNT_DOWN).andIn("Platform", platforms)
                .andLessThanEquals("StartTime", time).andGreaterThan("EndTime", time);
        Integer readTimes = readTimeMapper.sumReadTimesBySqlQuery(sqlQuery);
        if (readTimes == null) {
            readTimes = 0;
        }
        nkvService.set(key, readTimes, DateConstants.SECONDS_FIVE_MINUTES);
        return readTimes;
    }

    private void removeCountDownReadTimeCache(long userId, long time) {
        int dayTime = DateUtil.getIntDate(time);
        String key = keyMaker.make(NAMESPACE_COUNTDOWN_READ_TIMES, userId + "#" + dayTime);
        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
                return;
            }
        }
    }

    public ReadTime getLatestDeadLineReadTime(long userId, boolean useCache) {
        String key = keyMaker.make(NAMESPACE_LATEST_DEADLINE_READ_TIME, userId);
        if (useCache) {
            Object obj = nkvService.get(key);
            if (obj instanceof ReadTime) {
                return (ReadTime) obj;
            } else if (obj != null) {
                return null;
            }
        }

        Set<ClientPlatform> platforms = CollectionUtil
                .createSet(ClientPlatform.ANDROID, ClientPlatform.IPHONE, ClientPlatform.CLIENT);
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("UserId", userId).andEquals("Type", ReadTimeType.DEAD_LINE).andIn("Platform", platforms)
                .order("EndTime", OrderRule.DESC);
        ReadTime readTime = getBySqlQuery(sqlQuery);
        nkvService.set(key, readTime == null ? "1" : readTime, DateConstants.SECONDS_FIVE_MINUTES);
        return readTime;
    }

    private void removeLatestDeadLineReadTimeCache(long userId) {
        String key = keyMaker.make(NAMESPACE_LATEST_DEADLINE_READ_TIME, userId);
        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
                return;
            }
        }
    }

    public ReadTime getDeadLineReadTime(long userId, long time) {
        int dayTime = DateUtil.getIntDate(time);
        String key = keyMaker.make(NAMESPACE_DEADLINE_READ_TIME, userId + "#" + dayTime);
        Object obj = nkvService.get(key);
        if (obj instanceof ReadTime) {
            return (ReadTime) obj;
        } else if (obj != null) {
            return null;
        }

        Set<ClientPlatform> platforms = CollectionUtil
                .createSet(ClientPlatform.ANDROID, ClientPlatform.IPHONE, ClientPlatform.CLIENT);
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("UserId", userId).andEquals("Type", ReadTimeType.DEAD_LINE).andIn("Platform", platforms)
                .andLessThan("StartTime", time).andGreaterThanEquals("EndTime", time);
        ReadTime readTime = getBySqlQuery(sqlQuery);
        nkvService.set(key, readTime == null ? "1" : readTime, DateConstants.SECONDS_FIVE_MINUTES);
        return readTime;
    }

    private void removeDeadLineReadTime(long userId, long time) {
        int dayTime = DateUtil.getIntDate(time);
        String key = keyMaker.make(NAMESPACE_DEADLINE_READ_TIME, userId + "#" + dayTime);
        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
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

    public Map<String, ReadTime> getReadTimeMap(long userId, ReadTimeGainWay gainWay, Collection<String> relatedIds) {
        return readTimeMapper.getReadTimeMap(userId, gainWay, relatedIds);
    }
}
