package com.netease.snailreader.service.readtime.impl.business.adapter;

import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.adapter.ValueSupplier;
import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.business.service.ExpireReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadLogService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.ReadFreeType;

/**
 * @author baizhichao
 */
@Service
public class ReadDataAdapter {
    private static final Logger logger = LoggerFactory.getLogger(ReadDataAdapter.class);

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(ReadDataAdapter.class);

    private static final String NAMESPACE_DAY_READ_WORDS = "dayReadWords_v2";

    private static final String NAMESPACE_DAY_READ_TIMES = "dayReadTimes_v2";

    private static final String NAMESPACE_DAY_FREE_READ_TIMES = "dayFreeReadTimes_v3";

    @Autowired
    private NkvService nkvService;

    @Autowired
    private LocalReadLogService localReadLogService;

    @Autowired
    private LocalReadTimeService localReadTimeService;

    @Autowired
    private ExpireReadTimeService expireReadTimeService;

    @Autowired
    private ReadLogStatisService readLogStatisService;

    /**
     * 更新用户当天已经阅读的字数
     *
     * @param addDayReadWords 增加的阅读字数
     * @return 当天累计阅读字数
     */
    public int addDayReadWords(final long userId, long time, int addDayReadWords) {
        final long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        final long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;

        String key = keyMaker.make(NAMESPACE_DAY_READ_WORDS, userId + "#" + dayZeroTime);
        if (nkvService.getLock(key + "#fix_remove", DateConstants.SECONDS_FIVE_MINUTES)) {
            removeDayReadWordsCache(userId, time);
        }

        return nkvService.incrCounter(key, addDayReadWords, new ValueSupplier<Void, Integer>() {
            @Override
            public Integer get(Void key) {
                SqlQuery sqlQuery = new SqlQuery();
                sqlQuery.whereEquals("UserId", userId).andGreaterThanEquals("StartTime", dayZeroTime)
                        .andLessThan("StartTime", dayEndTime);
                return localReadLogService.sumReadWordsBySqlQuery(sqlQuery);
            }
        });
    }

    /**
     * 清除用户当天已经阅读的字数缓存
     */
    public void removeDayReadWordsCache(long userId, long time) {
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        String key = keyMaker.make(NAMESPACE_DAY_READ_WORDS, userId + "#" + dayZeroTime);

        if (logger.isDebugEnabled()) {
            logger.debug("removeDayReadWordsCache of {}", key);
        }

        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
                return;
            }
        }
    }

    /**
     * 更新用户当天已经阅读的时长（包含免费阅读时长）
     *
     * @param addDayReadTimes 增加的阅读时长,单位秒
     * @return 当天累计阅读时长
     */
    public int addDayReadTimes(final long userId, long time, int addDayReadTimes) {
        final long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        final long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;

        String key = keyMaker.make(NAMESPACE_DAY_READ_TIMES, userId + "#" + dayZeroTime);
        if (nkvService.getLock(key + "#fix_remove", DateConstants.SECONDS_FIVE_MINUTES)) {
            removeDayReadTimesCache(userId, time);
        }

        return nkvService.incrCounter(key, addDayReadTimes, new ValueSupplier<Void, Integer>() {
            @Override
            public Integer get(Void key) {
                SqlQuery sqlQuery = new SqlQuery();
                sqlQuery.whereEquals("UserId", userId).andGreaterThanEquals("StartTime", dayZeroTime)
                        .andLessThan("StartTime", dayEndTime);
                return localReadLogService.sumReadTimesBySqlQuery(sqlQuery);
            }
        });
    }

    /**
     * 清除用户当天已经阅读的时长缓存
     */
    public void removeDayReadTimesCache(long userId, long time) {
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        String key = keyMaker.make(NAMESPACE_DAY_READ_TIMES, userId + "#" + dayZeroTime);

        if (logger.isDebugEnabled()) {
            logger.debug("removeDayReadTimesCache of {}", key);
        }

        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
                return;
            }
        }
    }

    /**
     * 获取用户当天所有免费阅读的时长
     */
    public int addDayFreeReadTimes(final long userId, final long time, int by) {
        final long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        final long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;

        String key = keyMaker.make(NAMESPACE_DAY_FREE_READ_TIMES, userId + "#" + dayZeroTime);
        if (nkvService.getLock(key + "#fix_remove", DateConstants.SECONDS_FIVE_MINUTES)) {
            removeDayFreeReadTimesCache(userId, time);
        }

        return nkvService.incrCounter(key, by, new ValueSupplier<Void, Integer>() {
            @Override
            public Integer get(Void key) {
                SqlQuery sqlQuery = new SqlQuery();
                sqlQuery.whereEquals("UserId", userId).andGreaterThanEquals("StartTime", dayZeroTime)
                        .andLessThan("StartTime", dayEndTime).andGreaterThanEquals("Free", ReadFreeType.MIN_FREE_VALUE);
                return localReadLogService.sumReadTimesBySqlQuery(sqlQuery);
            }
        });
    }

    public void removeDayFreeReadTimesCache(long userId, long time) {
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        String key = keyMaker.make(NAMESPACE_DAY_FREE_READ_TIMES, userId + "#" + dayZeroTime);

        if (logger.isDebugEnabled()) {
            logger.debug("removeDayFreeReadTimesCache of {}", key);
        }

        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
                return;
            }
        }
    }

    /**
     * 获取用户当天已经使用的阅读时长，计算公式：当日阅读时长 - 免费阅读时长
     */
    public int getUsedDayReadTimes(long userId, long time) {
        int dayReadTimes = addDayReadTimes(userId, time, 0);
        int dayFreeReadTimes = addDayFreeReadTimes(userId, time, 0);
        return dayReadTimes - dayFreeReadTimes;
    }

    /**
     * @return 当天剩余可用阅读时长
     */
    public int getLeftDayReadTimes(long userId, long time) {
        long leftDayMillis = DateUtil.getDayZeroTime(time).plusDays(1).getMillis() - time;
        int leftDaySeconds = (int) (leftDayMillis / 1000);

        long expireTime = expireReadTimeService.getExpireTime(userId, true);
        if (expireTime > time) {
            return leftDaySeconds;
        }

        int totalDayReadTimes = localReadTimeService.getCountDownReadTimes(userId, time);
        int usedDayReadTimes = getUsedDayReadTimes(userId, time);
        int leftDayReadTimes = totalDayReadTimes - usedDayReadTimes;
        return leftDayReadTimes <= 0 ? 0 : leftDayReadTimes;
    }

    /**
     * 获取某天之前的阅读时长，截止到当天的0点
     */
    public int getTotalReadTimesBefore(long userId, long beforeTime) {
        int dayTime = DateUtil.getIntDate(beforeTime);
        String key = keyMaker.make("readTimesBefore", userId + "#" + dayTime);
        Object obj = nkvService.get(key);
        if (obj instanceof Integer) {
            return (int) obj;
        }

        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("UserId", userId).andLessThan("DayTime", dayTime);
        int readTimes = readLogStatisService.sumReadTimes(sqlQuery);
        nkvService.set(key, readTimes, DateConstants.SECONDS_FIVE_MINUTES);
        return readTimes;
    }

    public int getTotalReadTimes(long userId) {
        long time = System.currentTimeMillis();
        return getTotalReadTimesBefore(userId, time) + addDayReadTimes(userId, time, 0);
    }
}
