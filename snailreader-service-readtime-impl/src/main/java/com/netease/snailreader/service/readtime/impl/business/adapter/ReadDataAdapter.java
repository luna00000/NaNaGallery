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
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadLogService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;

/**
 * @author baizhichao
 */
@Service
public class ReadDataAdapter {
    private static final Logger logger = LoggerFactory.getLogger(ReadDataAdapter.class);

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(ReadDataAdapter.class);

    private static final String NAMESPACE_DAY_READ_WORDS = "dayReadWords_v2";

    private static final String NAMESPACE_DAY_READ_TIMES = "dayReadTimes_v2";

    private static final String NAMESPACE_DAY_EFFECTIVE_READ_TIMES = "dayEffectiveReadTimes";

    @Autowired
    private LocalReadLogService localReadLogService;

    @Autowired
    private LocalReadTimeService localReadTimeService;

    @Autowired
    private ReadLogStatisService readLogStatisService;

    @Autowired
    private NkvService nkvService;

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
     * 更新用户当天已经阅读的时长
     *
     * @param addDayReadTimes 增加的阅读时长,单位秒
     * @return 当天累计阅读时长
     */
    public int addUsedDayReadTimes(final long userId, long time, int addDayReadTimes) {
        final long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        final long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;

        String key = keyMaker.make(NAMESPACE_DAY_READ_TIMES, userId + "#" + dayZeroTime);
        if (nkvService.getLock(key + "#fix_remove", DateConstants.SECONDS_FIVE_MINUTES)) {
            removeUsedDayReadTimesCache(userId, time);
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
    public void removeUsedDayReadTimesCache(long userId, long time) {
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        String key = keyMaker.make(NAMESPACE_DAY_READ_TIMES, userId + "#" + dayZeroTime);

        if (logger.isDebugEnabled()) {
            logger.debug("removeUsedDayReadTimesCache of {}", key);
        }

        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
                return;
            }
        }
    }

    /**
     * @return 当天剩余可用阅读时长
     */
    public int getLeftDayReadTimes(long userId, long time) {
        long leftDayMillis = DateUtil.getDayZeroTime(time).plusDays(1).getMillis() - time;
        int leftDaySeconds = (int) (leftDayMillis / 1000);

        long deadLineReadTime = localReadTimeService.getDeadLineReadTime(userId, true);
        if (deadLineReadTime > time) {
            return leftDaySeconds;
        }

        int totalDayReadTimes = localReadTimeService.getCountDownReadTimes(userId, time);
        int usedDayReadTimes = addUsedDayReadTimes(userId, time, 0);
        int leftDayReadTimes = totalDayReadTimes - usedDayReadTimes;
        if (leftDayReadTimes <= 0) {
            return 0;
        }
        return leftDayReadTimes;
    }

    public int addDayEffectiveReadTimes(final long userId, long time, int addEffectiveReadTimes) {
        final long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        final long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;

        String key = keyMaker.make(NAMESPACE_DAY_EFFECTIVE_READ_TIMES, userId + "#" + dayZeroTime);
        if (nkvService.getLock(key + "#fix_remove", DateConstants.SECONDS_FIVE_MINUTES)) {
            removeDayEffectiveReadTimesCache(userId, time);
        }

        return nkvService.incrCounter(key, addEffectiveReadTimes, new ValueSupplier<Void, Integer>() {
            @Override
            public Integer get(Void key) {
                SqlQuery sqlQuery = new SqlQuery();
                sqlQuery.whereEquals("UserId", userId).andGreaterThanEquals("StartTime", dayZeroTime)
                        .andLessThan("StartTime", dayEndTime);
                return localReadLogService.sumEffectiveReadTimesBySqlQuery(sqlQuery);
            }
        });
    }

    public void removeDayEffectiveReadTimesCache(long userId, long time) {
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        String key = keyMaker.make(NAMESPACE_DAY_EFFECTIVE_READ_TIMES, userId + "#" + dayZeroTime);

        if (logger.isDebugEnabled()) {
            logger.debug("removeDayEffectiveReadTimesCache of {}", key);
        }

        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
                return;
            }
        }
    }

    /**
     * 获取某天之前的有效阅读时长，截止到当天的0点
     */
    public int getEffectiveReadTimesBefore(long userId, long beforeTime) {
        int dayTime = DateUtil.getIntDate(beforeTime);
        String key = keyMaker.make("effectiveReadTimesBefore", userId + "#" + dayTime);
        Object obj = nkvService.get(key);
        if (obj instanceof Integer) {
            return (int) obj;
        }

        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("UserId", userId).andLessThan("DayTime", dayTime);
        int effectiveReadTimes = readLogStatisService.sumEffectiveReadTimes(sqlQuery);
        nkvService.set(key, effectiveReadTimes, DateConstants.SECONDS_FIVE_MINUTES);
        return effectiveReadTimes;
    }

    public int getTotalEffectiveReadTimes(long userId) {
        long time = System.currentTimeMillis();
        return getEffectiveReadTimesBefore(userId, time) + addDayEffectiveReadTimes(userId, time, 0);
    }
}
