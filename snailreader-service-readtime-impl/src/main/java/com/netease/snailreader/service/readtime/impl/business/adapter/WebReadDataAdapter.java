package com.netease.snailreader.service.readtime.impl.business.adapter;

import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.cache.annotation.SingleCache;
import com.netease.snailreader.common.component.cache.annotation.SingleInvalidCache;
import com.netease.snailreader.common.component.concurrent.annotation.SyncOption;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.business.service.WebLocalReadLogService;
import com.netease.snailreader.service.readtime.impl.business.service.WebReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;

/**
 * @author baizhichao
 */
@Service
public class WebReadDataAdapter {

    @Autowired
    private Delegate delegate;

    @Service
    static class Delegate {

        private static final String NAMESPACE_DAY_READ_WORDS = "dayReadWords_v2";

        private static final String NAMESPACE_DAY_READ_TIMES = "dayReadTimes_v2";

        @Autowired
        private WebLocalReadLogService localReadLogService;

        @Autowired
        private WebReadLogStatisService readLogStatisService;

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

        @SingleCache(namespace = "readTimesBefore",
                     key = "#userId + '#' + #thisObject.getDayZeroTime(#beforeTime)",
                     expireSeconds = DateConstants.SECONDS_FIVE_MINUTES)
        public int getTotalReadTimesBefore(long userId, long beforeTime) {
            int dayTime = DateUtil.getIntDate(beforeTime);
            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.whereEquals("UserId", userId).andLessThan("DayTime", dayTime);
            return readLogStatisService.sumReadTimes(sqlQuery);
        }

        @SingleCache(namespace = "dayBookReadTimes",
                     key = "#userId + '#' + #bookId + '#' + #dayTime",
                     expireSeconds = DateConstants.SECONDS_PER_MINUTE)
        public int getDayBookReadTimes(long userId, long bookId, int dayTime) {
            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.whereEquals("UserId", userId).andEquals("BookId", bookId).andEquals("DayTime", dayTime);
            return readLogStatisService.sumReadTimes(sqlQuery);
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
     * 获取某天之前的阅读时长，截止到当天的0点
     */
    public int getTotalReadTimesBefore(long userId, long beforeTime) {
        return delegate.getTotalReadTimesBefore(userId, beforeTime);
    }

    /**
     * 获取用户所有的阅读时长
     */
    public int getTotalReadTimes(long userId) {
        long time = System.currentTimeMillis();
        return getTotalReadTimesBefore(userId, time) + getDayReadTimes(userId, time);
    }

    /**
     * 获取用户某天阅读某本书籍的时长
     */
    public int getDayBookReadTimes(long userId, long bookId, int dayTime) {
        return delegate.getDayBookReadTimes(userId, bookId, dayTime);
    }
}
