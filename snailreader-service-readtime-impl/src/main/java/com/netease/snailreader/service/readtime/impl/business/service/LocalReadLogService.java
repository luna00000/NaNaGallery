package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;

import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.util.Pairs;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadLogLongLongPairMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadLogMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadLogStringMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * @author baizhichao
 */
@Service
public class LocalReadLogService {
    private static final Logger logger = LoggerFactory.getLogger(LocalReadLogService.class);

    @Autowired
    private ReadLogMapper readLogMapper;

    @Autowired
    private ReadLogLongLongPairMapper readLogLongLongPairMapper;

    @Autowired
    private ReadLogStringMapper readLogStringMapper;

    @Autowired
    @Qualifier("sharedExecutorService")
    private ExecutorService executorService;

    private static final SqlInsert SQL_INSERT = new SqlInsert().mappingAllFields(ReadLog.class, "id")
                                                               .mappingField("MD5", "md5").mappingLiteral("Id", "seq");

    @Transactional(rollbackFor = Exception.class)
    public void addReadLog(long userId, Collection<ReadLog> readLogs) {

        long time = System.currentTimeMillis();
        for (ReadLog readLog : readLogs) {
            readLog.setUserId(userId);
            readLog.setCreateTime(time);
            if (!readLog.validate()) {
                logger.warn("invalidate readlog, userId:{}, readlog:{}", userId, JacksonUtil.toString(readLog));
                throw new IllegalArgumentException("bad value of readlog");
            }
        }

        removeRepeated(userId, readLogs);

        if (CollectionUtils.isEmpty(readLogs)) {
            return;
        }

        readLogMapper.insertCollection(SQL_INSERT, readLogs);
        restoreReadLog(userId); //结算统计不能以readLog表为依据
    }

    /**
     * 插入前去掉重复的ReadLog
     */
    private void removeRepeated(long userId, Collection<ReadLog> readLogs) {
        if (CollectionUtils.isEmpty(readLogs)) {
            return;
        }

        Set<String> md5s = new LinkedHashSet<>(readLogs.size());
        for (ReadLog readLog : readLogs) {
            md5s.add(readLog.getMd5());
        }

        SqlQuery sqlQuery = new SqlQuery().columns("MD5");
        sqlQuery.whereEquals("UserId", userId).andIn("MD5", md5s, true);
        Set<String> repeatedMd5s = new HashSet<>(readLogStringMapper.partiallySelectListNoLimit(sqlQuery));
        for (Iterator<ReadLog> it = readLogs.iterator(); it.hasNext(); ) {
            ReadLog readLog = it.next();
            if (repeatedMd5s.contains(readLog.getMd5())) {
                it.remove();
            }
        }
    }

    private void restoreReadLog(final long userId) {
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                SqlQuery sqlQuery = new SqlQuery().whereEquals("UserId", userId);
                int count = readLogMapper.countBySqlQuery(sqlQuery);
                if (count <= 1000) {
                    return;
                }

                long time = System.currentTimeMillis();
                long beforeTime = DateUtil.getDayZeroTime(time).plusDays(-90).getMillis();
                readLogMapper.restoreReadLog(userId, beforeTime);
            }
        });
    }

    public int sumReadTimesBySqlQuery(SqlQuery sqlQuery) {
        Integer result = readLogMapper.sumReadTimesBySqlQuery(sqlQuery);
        return result == null ? 0 : result;
    }

    public int sumEffectiveReadTimesBySqlQuery(SqlQuery sqlQuery) {
        Integer result = readLogMapper.sumEffectiveReadTimesBySqlQuery(sqlQuery);
        return result == null ? 0 : result;
    }

    public int sumReadWordsBySqlQuery(SqlQuery sqlQuery) {
        Integer result = readLogMapper.sumReadWordsBySqlQuery(sqlQuery);
        return result == null ? 0 : result;
    }

    public List<Long> getUserIdByPageQuery(SqlPageQuery sqlPageQuery) {
        return readLogMapper.getUserIdByPageQuery(sqlPageQuery);
    }

    public List<Long> getBookIdByPageQuery(SqlPageQuery sqlPageQuery) {
        return readLogMapper.getBookIdByPageQuery(sqlPageQuery);
    }

    public List<ReadLogStatis> getStatises(SqlQuery sqlQuery) {
        return readLogMapper.getStatises(sqlQuery);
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
        return Pairs.toHashMap(readLogLongLongPairMapper.partiallySelectListNoLimit(sqlQuery));
    }
}
