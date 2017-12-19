package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;
import java.util.concurrent.Callable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.redis.RedisLock;
import com.netease.snailreader.common.component.sql.SqlQuery;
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

    private static final Logger logger = LoggerFactory.getLogger(LocalReadTimeService.class);

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(LocalReadTimeService.class);

    private static final String NAMESPACE_COUNTDOWN_READ_TIMES = "countDownReadTimes_v2";

    @Autowired
    private ReadTimeMapper readTimeMapper;

    @Autowired
    private NkvService nkvService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    public void addReadTime(ReadTime readTime) {
        readTimeMapper.addReadTime(readTime);

        long userId = readTime.getUserId();
        if (readTime.getType() == ReadTimeType.COUNT_DOWN) {
            removeCountDownReadTimeCache(userId, readTime.getStartTime());
        }
    }

    public int getCountDownReadTimes(final long userId, final long time) {
        int dayTime = DateUtil.getIntDate(time);
        final String key = keyMaker.make(NAMESPACE_COUNTDOWN_READ_TIMES, userId + "#" + dayTime);
        Object obj = nkvService.get(key);
        if (obj instanceof Integer) {
            return (int) obj;
        }
        return doInCountDownReadTimesLock(userId, dayTime, new Callable<Integer>() {
            @Override
            public Integer call() {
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
        });
    }

    private void removeCountDownReadTimeCache(long userId, long time) {
        int dayTime = DateUtil.getIntDate(time);
        final String key = keyMaker.make(NAMESPACE_COUNTDOWN_READ_TIMES, userId + "#" + dayTime);
        try {
            doInCountDownReadTimesLock(userId, dayTime, new Callable<Object>() {
                @Override
                public Object call() {
                    for (int i = 0; i < 3; i++) {
                        if (nkvService.remove(key)) {
                            return null;
                        }
                    }
                    return null;
                }
            });
        } catch (Exception e) {
            logger.error("error removeCountDownReadTimeCache userId=" + userId + ",time=" + time, e);
        }
    }

    private <T> T doInCountDownReadTimesLock(long userId, int dayTime, Callable<T> callable) {
        String lockKey = keyMaker.make("countDownReadTimesLock", userId + "#" + dayTime);
        RedisLock redisLock = new RedisLock(stringRedisTemplate, lockKey);
        if (redisLock.tryLock(DateConstants.SECONDS_PER_MINUTE, 100, 25)) {
            try {
                return callable.call();
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                redisLock.unlock();
            }
        } else {
            throw new IllegalStateException("get countDownReadTimesLock timeout");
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
