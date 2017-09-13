package com.netease.snailreader.service.readtime.impl.business.adapter;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.adapter.ValueSupplier;
import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.business.service.BookExchangeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadLogService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.entity.BookExchangeRecord;

/**
 * @author baizhichao
 */
@Service
public class ReadDataAdapter {
    private static final Logger logger = LoggerFactory.getLogger(ReadDataAdapter.class);

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(ReadDataAdapter.class);

    private static final String NAMESPACE_DAY_READ_WORDS = "dayReadWords_v2";

    private static final String NAMESPACE_DAY_READ_TIMES = "dayReadTimes_v2";

    private static final String NAMESPACE_DAY_EXCHANGED_READ_TIMES = "dayExchangedReadTimes";

    private static final String NAMESPACE_DAY_EFFECTIVE_READ_TIMES = "dayEffectiveReadTimes";

    @Autowired
    private NkvService nkvService;

    @Autowired
    private LocalReadLogService localReadLogService;

    @Autowired
    private LocalReadTimeService localReadTimeService;

    @Autowired
    private ReadLogStatisService readLogStatisService;

    @Autowired
    private BookExchangeService bookExchangeService;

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
     * 更新用户当天已经阅读的时长（剔除兑换书籍的阅读时长）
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

        int usedReadTimes = nkvService.incrCounter(key, addDayReadTimes, new ValueSupplier<Void, Integer>() {
            @Override
            public Integer get(Void key) {
                SqlQuery sqlQuery = new SqlQuery();
                sqlQuery.whereEquals("UserId", userId).andGreaterThanEquals("StartTime", dayZeroTime)
                        .andLessThan("StartTime", dayEndTime);
                return localReadLogService.sumReadTimesBySqlQuery(sqlQuery);
            }
        });
        return usedReadTimes - addExchangedDayReadTimes(userId, time, 0);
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
     * 获取用户当天所有兑换书籍阅读的时长
     */
    public int addExchangedDayReadTimes(final long userId, final long time, int addExchangedDayReadTimes) {
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();

        String key = keyMaker.make(NAMESPACE_DAY_EXCHANGED_READ_TIMES, userId + "#" + dayZeroTime);
        if (nkvService.getLock(key + "#fix_remove", DateConstants.SECONDS_FIVE_MINUTES)) {
            removeExchangedDayReadTimesCache(userId, time);
        }

        return nkvService.incrCounter(key, addExchangedDayReadTimes, new ValueSupplier<Void, Integer>() {
            @Override
            public Integer get(Void key) {
                return getExchangedDayReadTimes(userId, time);
            }
        });
    }

    public void removeExchangedDayReadTimesCache(long userId, long time) {
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        String key = keyMaker.make(NAMESPACE_DAY_EXCHANGED_READ_TIMES, userId + "#" + dayZeroTime);

        if (logger.isDebugEnabled()) {
            logger.debug("removeExchangedDayReadTimesCache of {}", key);
        }

        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
                return;
            }
        }
    }

    private int getExchangedDayReadTimes(long userId, long time) {
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;
        long anchor = 0L;
        int result = 0;
        while (true) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, 1000);
            sqlPageQuery.setPageLimit(false);
            sqlPageQuery.whereEquals("UserId", userId).andGreaterThanEquals("StartTime", dayZeroTime)
                        .andLessThan("StartTime", dayEndTime).andGreaterThan("BookId", anchor).orderAsc("BookId");
            List<Long> bookIds = localReadLogService.getBookIdByPageQuery(sqlPageQuery);
            if (bookIds.isEmpty()) {
                break;
            }
            anchor = bookIds.get(bookIds.size() - 1);

            Set<Long> beforeTodayBookIds = new HashSet<>(bookIds.size());
            List<BookExchangeRecord> records = bookExchangeService.getRecords(userId, bookIds);
            for (Iterator<BookExchangeRecord> it = records.iterator(); it.hasNext(); ) {
                BookExchangeRecord record = it.next();
                if (record.getCreateTime() <= dayZeroTime) {
                    beforeTodayBookIds.add(record.getBookId());
                } else {
                    SqlQuery sqlQuery = new SqlQuery();
                    sqlQuery.whereEquals("UserId ", userId).andEquals("BookId", record.getBookId())
                            .andGreaterThanEquals("StartTime", record.getCreateTime())
                            .andLessThan("StartTime", dayEndTime);
                    result += localReadLogService.sumReadTimesBySqlQuery(sqlQuery);
                }
            }

            if (!beforeTodayBookIds.isEmpty()) {
                SqlQuery sqlQuery = new SqlQuery();
                sqlQuery.whereEquals("UserId ", userId).andIn("BookId", beforeTodayBookIds)
                        .andGreaterThanEquals("StartTime", dayZeroTime).andLessThan("StartTime", dayEndTime);
                result += localReadLogService.sumReadTimesBySqlQuery(sqlQuery);
            }

            if (bookIds.size() < 1000) {
                break;
            }
        }
        return result;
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
