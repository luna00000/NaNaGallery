package com.netease.snailreader.service.readtime.impl.business.adapter;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.netease.snailreader.common.component.adapter.ValueSupplier;
import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.business.service.BookExchangeService;
import com.netease.snailreader.service.readtime.impl.business.service.ExpireReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadLogService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.PropertiesService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PropertyName;
import com.netease.snailreader.service.readtime.impl.entity.BookExchangeRecord;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.util.SimpleConfig;

/**
 * @author baizhichao
 */
@Service
public class ReadDataAdapter {
    private static final Logger logger = LoggerFactory.getLogger(ReadDataAdapter.class);

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(ReadDataAdapter.class);

    private static final String NAMESPACE_DAY_READ_WORDS = "dayReadWords_v2";

    private static final String NAMESPACE_DAY_READ_TIMES = "dayReadTimes_v2";

    private static final String NAMESPACE_DAY_EXCHANGED_READ_TIMES = "dayExchangedReadTimes_v4";

    private static final String NAMESPACE_DAY_FREE_READ_TIMES = "dayFreeReadTimes_v2";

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

    @Autowired
    private BookExchangeService bookExchangeService;

    @Autowired
    private PropertiesService propertiesService;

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

    private Supplier<Set<String>> cachedFreeWifiMacAddresses = Suppliers
            .memoizeWithExpiration(new Supplier<Set<String>>() {
                @Override
                public Set<String> get() {
                    SimpleConfig config = propertiesService.getConfig(PropertyName.FREE_WIFI_CONFIG);
                    Set<String> macAddresses = new HashSet<>();
                    for (Map.Entry<String, String> entry : config.entrySet()) {
                        if (entry.getKey().startsWith("mac.") && StringUtils.isNotBlank(entry.getValue())) {
                            macAddresses.add(entry.getValue());
                        }
                    }
                    return Collections.unmodifiableSet(macAddresses);
                }
            }, 1, TimeUnit.MINUTES);

    public boolean isFree(ReadLog readLog) {
        return cachedFreeWifiMacAddresses.get().contains(readLog.getWifiMacAddress());
    }

    private SqlQuery assembleReadLogQuery(long userId, Object bookId, Long fromTime, Long toTime, Boolean free) {
        Set<String> freeWifiMacAddresses = null;
        if (free != null) {
            freeWifiMacAddresses = cachedFreeWifiMacAddresses.get();
            if (free && freeWifiMacAddresses.isEmpty()) {
                return null;
            }
        }

        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("UserId", userId);
        if (bookId != null) {
            if (bookId instanceof Long) {
                sqlQuery.andEquals("BookId", bookId);
            } else if (bookId instanceof Collection && ((Collection<?>) bookId).size() > 0) {
                sqlQuery.andIn("BookId", (Collection<?>) bookId);
            }
        }
        if (fromTime != null) {
            sqlQuery.andGreaterThanEquals("StartTime", fromTime);
        }
        if (toTime != null) {
            sqlQuery.andLessThan("StartTime", toTime);
        }

        if (free != null) {
            if (free) {
                sqlQuery.andIn("WifiMacAddress", freeWifiMacAddresses);
            } else if (!freeWifiMacAddresses.isEmpty()) {
                sqlQuery.and().leftBracket().whereNotIn("WifiMacAddress", freeWifiMacAddresses)
                        .orIsNull("WifiMacAddress").rightBracket();
            }
        }
        return sqlQuery;
    }

    public int sumReadTimes(long userId, Object bookId, Long fromTime, Long toTime, Boolean free) {
        SqlQuery sqlQuery = assembleReadLogQuery(userId, bookId, fromTime, toTime, free);
        if (sqlQuery == null) {
            return 0;
        }
        return localReadLogService.sumReadTimesBySqlQuery(sqlQuery);
    }

    /**
     * 更新用户当天已经阅读的时长（包含兑换书籍的阅读时长）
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
                return sumReadTimes(userId, null, dayZeroTime, dayEndTime, null);
            }
        });
    }

    public static void main(String[] args) {
        final long dayZeroTime = DateUtil.getDayZeroTime(System.currentTimeMillis()).getMillis();
        System.out.println(keyMaker.make(NAMESPACE_DAY_READ_TIMES, 18807L + "#" + dayZeroTime));
        System.out.println(keyMaker.make(NAMESPACE_DAY_READ_WORDS, 18807L + "#" + dayZeroTime));
    }

    /**
     * 清除用户当天已经阅读的时长缓存
     */
    public void removeDayReadTimesCache(long userId, long time) {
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
     * 获取用户当天所有兑换书籍阅读的时长(不包括免费)
     */
    public int addDayExchangedReadTimes(final long userId, final long time, int addDayExchangedReadTimes) {
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();

        String key = keyMaker.make(NAMESPACE_DAY_EXCHANGED_READ_TIMES, userId + "#" + dayZeroTime);
        if (nkvService.getLock(key + "#fix_remove", DateConstants.SECONDS_FIVE_MINUTES)) {
            removeDayExchangedReadTimesCache(userId, time);
        }

        return nkvService.incrCounter(key, addDayExchangedReadTimes, new ValueSupplier<Void, Integer>() {
            @Override
            public Integer get(Void key) {
                return getDayExchangedReadTimes(userId, time);
            }
        });
    }

    public void removeDayExchangedReadTimesCache(long userId, long time) {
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

    private int getDayExchangedReadTimes(long userId, long time) {
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;
        long anchor = 0L;
        int result = 0;
        while (true) {
            SqlQuery sqlQuery = assembleReadLogQuery(userId, null, dayZeroTime, dayEndTime, false);
            if (sqlQuery == null) {
                break;//impossible to reach
            }
            sqlQuery.andGreaterThan("BookId", anchor).orderAsc("BookId");
            List<Long> bookIds = localReadLogService.getBookIdByPageQuery(sqlQuery.pageQuery(1, 1000, false));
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
                    result += sumReadTimes(userId, record.getBookId(), record.getCreateTime(), dayEndTime, false);
                }
            }

            if (!beforeTodayBookIds.isEmpty()) {
                result += sumReadTimes(userId, beforeTodayBookIds, dayZeroTime, dayEndTime, false);
            }

            if (bookIds.size() < 1000) {
                break;
            }
        }
        return result;
    }

    /**
     * 获取用户当天所有免费阅读的时长(Wifi Mac地址)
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
                return sumReadTimes(userId, null, dayZeroTime, dayEndTime, true);
            }
        });
    }

    public void removeDayFreeReadTimesCache(long userId, long time) {
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        String key = keyMaker.make(NAMESPACE_DAY_FREE_READ_TIMES, userId + "#" + dayZeroTime);

        if (logger.isDebugEnabled()) {
            logger.debug("removeFreeDayReadTimesCache of {}", key);
        }

        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
                return;
            }
        }
    }

    /**
     * 获取用户当天已经使用的阅读时长，计算公式：当日阅读时长 - 兑换书籍的阅读时长 - 免费阅读时长
     */
    public int getUsedDayReadTimes(long userId, long time) {
        int dayReadTimes = addDayReadTimes(userId, time, 0);
        int dayExchangedReadTimes = addDayExchangedReadTimes(userId, time, 0);
        int dayFreeReadTimes = addDayFreeReadTimes(userId, time, 0);
        return dayReadTimes - dayExchangedReadTimes - dayFreeReadTimes;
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
        if (leftDayReadTimes <= 0) {
            return 0;
        }
        return leftDayReadTimes;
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
