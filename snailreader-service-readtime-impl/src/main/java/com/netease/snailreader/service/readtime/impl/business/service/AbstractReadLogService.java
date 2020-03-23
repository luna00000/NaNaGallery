package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.collect.Sets;
import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.util.Pairs;
import com.netease.snailreader.common.ext.spring.jdbc.datasource.DataSource;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.ReadFreeType;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLog2StaisMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogIntegerMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogLongLongPairMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogLongMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogStringMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * @author baizhichao
 */
public abstract class AbstractReadLogService {
    protected final Logger logger = LoggerFactory.getLogger(getClass());

    private final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(getClass());

    @Autowired
    @Qualifier("unionKvService")
    protected KvService kvService;

    @Autowired
    @Qualifier("sharedExecutorService")
    protected ExecutorService executorService;

    abstract ReadLogMapper getReadLogMapper();

    abstract ReadLogLongLongPairMapper getReadLogLongLongPairMapper();

    abstract ReadLogStringMapper getReadLogStringMapper();

    abstract ReadLogIntegerMapper getReadLogIntegerMapper();

    abstract ReadLogLongMapper getReadLogLongMapper();

    abstract ReadLog2StaisMapper getReadLog2StaisMapper();

    private static final SqlInsert SQL_INSERT = new SqlInsert().mappingAllFields(ReadLog.class, "id")
                                                               .mappingLiteral("Id", "seq");

    private static final SqlInsert SQL_INSERT_NO_DEVICE_ID = new SqlInsert()
            .mappingAllFields(ReadLog.class, "id", "deviceId").mappingLiteral("Id", "seq");

    @Transactional(rollbackFor = Exception.class)
    public void addReadLog(long userId, Collection<ReadLog> readLogs, boolean deviceId) {
        if (CollectionUtils.isEmpty(readLogs)) {
            return;
        }

        long time = System.currentTimeMillis();
        for (ReadLog readLog : readLogs) {
            readLog.setUserId(userId);
            readLog.setCreateTime(time);
            if (!readLog.validate()) {
                logger.warn("invalidate readlog, userId:{}, readlog:{}", userId, JacksonUtil.toString(readLog));
                throw new IllegalArgumentException("bad value of readlog");
            }
        }

        getReadLogMapper().insertCollection(deviceId ? SQL_INSERT : SQL_INSERT_NO_DEVICE_ID, readLogs);
        restoreReadLog(userId); //结算统计不能以readLog表为依据
    }

    private void restoreReadLog(final long userId) {
        executorService.execute(() -> {
            String key = keyMaker.make("restoreLock", userId);
            if (!kvService.getLock(key, DateConstants.SECONDS_PER_HOUR)) {
                return;
            }

            SqlQuery sqlQuery = new SqlQuery().whereEquals("UserId", userId);
            int count = getReadLogMapper().count(sqlQuery);
            if (count <= 1000) {
                return;
            }

            long time = System.currentTimeMillis();
            long beforeTime = DateUtil.getDayZeroTime(time).plusDays(-90).getMillis();
            sqlQuery = new SqlQuery().whereEquals("UserId", userId).andLessThan("CreateTime", beforeTime);
            getReadLogMapper().delete(sqlQuery);
        });
    }

    public int sumReadTimesBySqlQuery(SqlQuery sqlQuery) {
        sqlQuery.columns("sum(ReadTimes)");
        Integer result = getReadLogIntegerMapper().partiallySelectOne(sqlQuery);
        return result == null ? 0 : result;
    }

    public int sumEffectiveReadTimesBySqlQuery(SqlQuery sqlQuery) {
        sqlQuery.columns("sum(EffectiveReadTimes)");
        Integer result = getReadLogIntegerMapper().partiallySelectOne(sqlQuery);
        return result == null ? 0 : result;
    }

    public int sumReadWordsBySqlQuery(SqlQuery sqlQuery) {
        sqlQuery.columns("sum(ReadWords)");
        Integer result = getReadLogIntegerMapper().partiallySelectOne(sqlQuery);
        return result == null ? 0 : result;
    }

    @DataSource("mirrorDataSource")
    public List<Long> getUserIdByPageQuery(SqlPageQuery sqlPageQuery) {
        SqlQuery sqlQuery = sqlPageQuery.getSqlQuery();
        sqlQuery.distinct().columns("UserId");
        return getReadLogLongMapper().partiallySelectList(sqlPageQuery);
    }

    @DataSource("mirrorDataSource")
    public List<Long> getBookIdByPageQuery(SqlPageQuery sqlPageQuery) {
        SqlQuery sqlQuery = sqlPageQuery.getSqlQuery();
        sqlQuery.distinct().columns("BookId");
        return getReadLogLongMapper().partiallySelectList(sqlPageQuery);
    }

    @DataSource("mirrorDataSource")
    public List<ReadLogStatis> getStatises(SqlQuery sqlQuery) {
        sqlQuery.columns("BookId", "sum(ReadTimes) as ReadTimes", "sum(EffectiveReadTimes) as EffectiveReadTimes",
                         "sum(ReadWords) as ReadWords").groupBy("BookId");
        return getReadLog2StaisMapper().partiallySelectListNoLimit(sqlQuery);
    }

    @DataSource("mirrorDataSource")
    public Map<Long, Integer> getFreeReadTimes(SqlQuery sqlQuery) {
        sqlQuery.columns("BookId", "sum(ReadTimes) as freeReadTimes")
                .andGreaterThanEquals("Free", ReadFreeType.MIN_FREE_VALUE).groupBy("BookId");
        List<ReadLogStatis> statis = getReadLog2StaisMapper().partiallySelectListNoLimit(sqlQuery);
        return statis.stream().collect(Collectors.toMap(ReadLogStatis::getBookId, ReadLogStatis::getFreeReadTimes));
    }

    public Set<String> getExistsMd5s(long userId, Collection<ReadLog> readLogs) {
        if (CollectionUtils.isEmpty(readLogs)) {
            return Sets.newHashSet();
        }

        Set<String> md5s = new LinkedHashSet<>(readLogs.size());
        for (ReadLog readLog : readLogs) {
            md5s.add(readLog.getMd5());
        }

        SqlQuery sqlQuery = new SqlQuery().columns("MD5");
        sqlQuery.whereEquals("UserId", userId).andIn("MD5", md5s, true);
        return new HashSet<>(getReadLogStringMapper().partiallySelectListNoLimit(sqlQuery));
    }

    /**
     * 查询最近一次阅读日志的时间(ReadLog.StartTime)，没有记录不返回
     */
    public Map<Long, Long> getLastReadLogTime(long bookId, Collection<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyMap();
        }

        SqlQuery sqlQuery = new SqlQuery().columns("UserId as First", "max(StartTime) as Second");
        sqlQuery.whereEquals("BookId", bookId).andIn("UserId", userIds, true);
        sqlQuery.groupBy("UserId");
        return Pairs.toHashMap(getReadLogLongLongPairMapper().partiallySelectListNoLimit(sqlQuery));
    }
}
