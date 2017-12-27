package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.cache.annotation.SingleCache;
import com.netease.snailreader.common.component.cache.annotation.SingleInvalidCache;
import com.netease.snailreader.common.component.concurrent.annotation.SyncExecute;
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
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;

/**
 * @author baizhichao
 */
@Service
public class LocalReadTimeService {

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(LocalReadTimeService.class);

    @Autowired
    private NkvService nkvService;

    @Autowired
    private ReadTimeMapper readTimeMapper;

    @Autowired
    private Delegate delegate;

    @Service
    static class Delegate {
        private static final String NAMESPACE_COUNTDOWN_READ_TIMES = "countDownReadTimes_v2";

        @Autowired
        private ReadTimeMapper readTimeMapper;

        public int getDayTime(long time) {
            return DateUtil.getIntDate(time);
        }

        @SyncExecute(namespace = NAMESPACE_COUNTDOWN_READ_TIMES,
                     key = "#userId + '#' + #thisObject.getDayTime(#time)",
                     expireMillis = 10000,
                     timeoutMillis = 2000)
        @SingleCache(namespace = NAMESPACE_COUNTDOWN_READ_TIMES,
                     key = "#userId + '#' + #thisObject.getDayTime(#time)",
                     expireSeconds = DateConstants.SECONDS_PER_MINUTE)
        public int getCountDownReadTimes(long userId, long time) {
            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.whereEquals("UserId", userId).andEquals("Type", ReadTimeType.COUNT_DOWN);
            sqlQuery.andIn("Platform", ClientPlatform.getAppClient());
            sqlQuery.andLessThanEquals("StartTime", time).andGreaterThan("EndTime", time);
            Integer readTimes = readTimeMapper.sumReadTimesBySqlQuery(sqlQuery);
            if (readTimes == null) {
                readTimes = 0;
            }
            return readTimes;
        }

        @SyncExecute(namespace = NAMESPACE_COUNTDOWN_READ_TIMES,
                     key = "#userId + '#' + #thisObject.getDayTime(#time)",
                     expireMillis = 10000,
                     timeoutMillis = 2000)
        @SingleInvalidCache(namespace = NAMESPACE_COUNTDOWN_READ_TIMES,
                            key = "#userId + '#' + #thisObject.getDayTime(#time)")
        public void removeCountDownReadTimeCache(long userId, long time) {
        }
    }

    public void addReadTime(ReadTime readTime) {
        readTimeMapper.addReadTime(readTime);

        long userId = readTime.getUserId();
        if (readTime.getType() == ReadTimeType.COUNT_DOWN) {
            delegate.removeCountDownReadTimeCache(userId, readTime.getStartTime());
        }
    }

    public int getCountDownReadTimes(long userId, long time) {
        return delegate.getCountDownReadTimes(userId, time);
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
