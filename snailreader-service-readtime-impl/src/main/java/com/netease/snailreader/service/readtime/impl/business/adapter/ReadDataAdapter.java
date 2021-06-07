package com.netease.snailreader.service.readtime.impl.business.adapter;

import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.cache.annotation.SingleCache;
import com.netease.snailreader.common.component.cache.annotation.SingleInvalidCache;
import com.netease.snailreader.common.component.concurrent.annotation.SyncOption;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.business.service.ExpireReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadLogService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadLogLegacyService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.ReadFreeType;

/**
 * @author baizhichao
 */
@Service
public class ReadDataAdapter {

    @Autowired
    private LocalReadTimeService localReadTimeService;

    @Autowired
    private ExpireReadTimeService expireReadTimeService;

    @Autowired
    private ReadLogLegacyService readLogLegacyService;

    @Autowired
    private Delegate delegate;

    @Service
    static class Delegate {

        private static final String NAMESPACE_DAY_READ_WORDS = "dayReadWords_v2";

        private static final String NAMESPACE_DAY_READ_TIMES = "dayReadTimes_v2";

        private static final String NAMESPACE_DAY_FREE_READ_TIMES = "dayFreeReadTimes_v3";

        @Autowired
        private LocalReadLogService localReadLogService;

        @Autowired
        private ReadLogStatisService readLogStatisService;

        @Autowired
        private ReadLogLegacyService readLogLegacyService;

        public long getDayZeroTime(long time) {
            return DateUtil.getDayZeroTime(time).getMillis();
        }

        @SingleCache(namespace = NAMESPACE_DAY_READ_WORDS,
                     key = "#userId + '#' + #thisObject.getDayZeroTime(#time)",
                     expireSeconds = DateConstants.SECONDS_FIVE_MINUTES,
                     syncOption = @SyncOption)
        public int getDayReadWords(long userId, long time) {
            long dayZeroTime = getDayZeroTime(time);
            long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;

            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.whereEquals("UserId", userId).andGreaterThanEquals("StartTime", dayZeroTime)
                    .andLessThan("StartTime", dayEndTime);
            return localReadLogService.sumReadWordsBySqlQuery(sqlQuery);
        }

        @SingleInvalidCache(namespace = NAMESPACE_DAY_READ_WORDS,
                            key = "#userId + '#' + #thisObject.getDayZeroTime(#time)",
                            syncOption = @SyncOption)
        public void removeDayReadWordsCache(long userId, long time) {
        }

        @SingleCache(namespace = NAMESPACE_DAY_READ_TIMES,
                     key = "#userId + '#' + #thisObject.getDayZeroTime(#time)",
                     expireSeconds = DateConstants.SECONDS_FIVE_MINUTES,
                     syncOption = @SyncOption)
        public int getDayReadTimes(long userId, long time) {
            long dayZeroTime = getDayZeroTime(time);
            long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;

            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.whereEquals("UserId", userId).andGreaterThanEquals("StartTime", dayZeroTime)
                    .andLessThan("StartTime", dayEndTime);
            return localReadLogService.sumReadTimesBySqlQuery(sqlQuery);
        }

        @SingleInvalidCache(namespace = NAMESPACE_DAY_READ_TIMES,
                            key = "#userId + '#' + #thisObject.getDayZeroTime(#time)",
                            syncOption = @SyncOption)
        public void removeDayReadTimesCache(long userId, long time) {
        }

        @SingleCache(namespace = NAMESPACE_DAY_FREE_READ_TIMES,
                     key = "#userId + '#' + #thisObject.getDayZeroTime(#time)",
                     expireSeconds = DateConstants.SECONDS_FIVE_MINUTES,
                     syncOption = @SyncOption)
        public int getDayFreeReadTimes(long userId, long time) {
            long dayZeroTime = getDayZeroTime(time);
            long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;

            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.whereEquals("UserId", userId).andGreaterThanEquals("StartTime", dayZeroTime)
                    .andLessThan("StartTime", dayEndTime).andGreaterThanEquals("Free", ReadFreeType.MIN_FREE_VALUE);
            return localReadLogService.sumReadTimesBySqlQuery(sqlQuery);
        }

        @SingleInvalidCache(namespace = NAMESPACE_DAY_FREE_READ_TIMES,
                            key = "#userId + '#' + #thisObject.getDayZeroTime(#time)",
                            syncOption = @SyncOption)
        public void removeDayFreeReadTimesCache(long userId, long time) {
        }

        @SingleCache(namespace = "readTimesBefore",
                     key = "#userId + '#' + #beforeDate",
                     expireSeconds = DateConstants.SECONDS_FIVE_MINUTES)
        public int getTotalReadTimesBefore(long userId, int beforeDate) {
            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.whereEquals("UserId", userId).andLessThan("DayTime", beforeDate);
            return readLogStatisService.sumReadTimes(sqlQuery);
        }

        @SingleCache(namespace = "readTimesBetween",
                     key = "#userId + '#' + #startDate + '#' + #endDate",
                     expireSeconds = DateConstants.SECONDS_FIVE_MINUTES)
        public int getTotalReadTimesBetween(long userId, int startDate, int endDate) {
            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.whereEquals("UserId", userId).andGreaterThanEquals("DayTime", startDate)
                    .andLessThan("DayTime", endDate);
            return readLogStatisService.sumReadTimes(sqlQuery);
        }

        @SingleCache(namespace = "readTimesLegacy", key = "#userId", expireSeconds = DateConstants.SECONDS_FIVE_MINUTES)
        public int getTotalLegacyReadTimes(long userId) {
            return readLogLegacyService.getTotalReadTimes(userId);
        }

        @SingleCache(namespace = "freeReadTimesBetween",
                     key = "#userId + '#' + #startDate + '#' + #endDate",
                     expireSeconds = DateConstants.SECONDS_FIVE_MINUTES)
        public int getTotalFreeReadTimesBetween(long userId, int startDate, int endDate) {
            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.whereEquals("UserId", userId).andGreaterThanEquals("DayTime", startDate)
                    .andLessThan("DayTime", endDate);
            return readLogStatisService.sumFreeReadTimes(sqlQuery);
        }
    }

    /**
     * 获取用户当天已经阅读的字数
     *
     * @return 当天累计阅读字数
     */
    public int getDayReadWords(long userId, long time) {
        return delegate.getDayReadWords(userId, time);
    }

    /**
     * 清除用户当天已经阅读的字数缓存
     */
    public void removeDayReadWordsCache(long userId, long time) {
        delegate.removeDayReadWordsCache(userId, time);
    }

    /**
     * 获取用户当天已经阅读的时长（包含免费阅读时长）
     *
     * @return 当天累计阅读时长
     */
    public int getDayReadTimes(long userId, long time) {
        return delegate.getDayReadTimes(userId, time);
    }

    /**
     * 清除用户当天已经阅读的时长缓存
     */
    public void removeDayReadTimesCache(long userId, long time) {
        delegate.removeDayReadTimesCache(userId, time);
    }

    /**
     * 获取用户当天所有免费阅读的时长
     */
    public int getDayFreeReadTimes(long userId, long time) {
        return delegate.getDayFreeReadTimes(userId, time);
    }

    /**
     * 清楚用户当天所有免费阅读的时长缓存
     */
    public void removeDayFreeReadTimesCache(long userId, long time) {
        delegate.removeDayFreeReadTimesCache(userId, time);
    }

    /**
     * 获取用户当天已经使用的阅读时长，计算公式：当日阅读时长 - 免费阅读时长
     */
    public int getUsedDayReadTimes(long userId, long time) {
        int dayReadTimes = getDayReadTimes(userId, time);
        int dayFreeReadTimes = getDayFreeReadTimes(userId, time);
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
        return Math.max(leftDayReadTimes, 0);
    }

    /**
     * 获取某天之前的阅读时长，截止到当天的0点
     */
    private int getTotalReadTimesBefore(long userId, long beforeTime) {
        int beforeDate = DateUtil.getIntDate(beforeTime);
        return delegate.getTotalReadTimesBefore(userId, beforeDate);
    }

    private int getTotalReadTimesBetween(long userId, long fromTime, long toTime) {
        int startDate = DateUtil.getIntDate(fromTime);
        int endDate = DateUtil.getIntDate(toTime);
        if (startDate == endDate) {
            return 0;
        }
        return delegate.getTotalReadTimesBetween(userId, startDate, endDate);
    }

    public int getTotalReadTimesAfter(long userId, long afterTime) {
        long time = System.currentTimeMillis();
        return getTotalReadTimesBetween(userId, afterTime, time) + getDayReadTimes(userId, time);
    }

    /**
     * 获取用户所有的阅读时长（不包含复制的）
     */
    public int getTotalReadTimes(long userId) {
        long time = System.currentTimeMillis();
        return getTotalReadTimesBefore(userId, time) + getDayReadTimes(userId, time);
    }

    /**
     * 获取用户所有复制的阅读时长
     */
    public int getTotalLegacyReadTimes(long userId) {
        return delegate.getTotalLegacyReadTimes(userId);
    }

    /**
     * 获取用户所有的阅读时长（包括复制的）
     */
    public int getTotalReadTimesWithLegacy(long userId) {
        return getTotalReadTimes(userId) + getTotalLegacyReadTimes(userId);
    }

    /**
     * 获取某几天内的免费阅读时长，截止到当天的0点
     */
    private int getTotalFreeReadTimesBetween(long userId, long fromTime, long toTime) {
        int startDate = DateUtil.getIntDate(fromTime);
        int endDate = DateUtil.getIntDate(toTime);
        if (startDate == endDate) {
            return 0;
        }
        return delegate.getTotalFreeReadTimesBetween(userId, startDate, endDate);
    }

    /**
     * 获取用户某时刻之后的免费阅读时长，包含当天
     */
    public int getTotalFreeReadTimes(long userId, long fromTime) {
        long time = System.currentTimeMillis();
        return getTotalFreeReadTimesBetween(userId, fromTime, time) + getDayFreeReadTimes(userId, time);
    }

    /**
     * 用户阅读历史复制（只复制总的阅读时间）
     */
    public void copyLegacyReadTimes(long fromUserId, long toUserId) {
        if (fromUserId == toUserId) {
            throw new IllegalArgumentException("fromUserId = toUserId");
        }

        SqlQuery sqlQuery = new SqlQuery().whereEquals("FromUserId", fromUserId);
        if (readLogLegacyService.count(sqlQuery) <= 0) {
            int totalReadTimes = getTotalReadTimes(fromUserId);
            int freeReadTimes = getTotalFreeReadTimes(fromUserId, 0);
            readLogLegacyService.add(toUserId, totalReadTimes, freeReadTimes, fromUserId);
        }
    }
}
