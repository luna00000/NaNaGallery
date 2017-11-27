package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.ExecutorService;

import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadLogMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;
import com.netease.snailreader.service.readtime.impl.util.JacksonUtil;

/**
 * @author baizhichao
 */
@Service
public class LocalReadLogService {
    private static final Logger logger = LoggerFactory.getLogger(LocalReadLogService.class);

    @Autowired
    private ReadLogMapper readLogMapper;

    @Autowired
    @Qualifier("sharedExecutorService")
    private ExecutorService executorService;

    @Transactional(rollbackFor = Exception.class)
    public int addReadLog(long userId, Collection<ReadLog> readLogs) {
        if (CollectionUtils.isEmpty(readLogs)) {
            return 0;
        }

        for (ReadLog readLog : readLogs) {
            readLog.setUserId(userId);
            readLog.setCreateTime(System.currentTimeMillis());
            if (!readLog.validate()) {
                logger.warn("invalidate readlog, userId:{}, readlog:{}", userId, JacksonUtil.toString(readLog));
                throw new IllegalArgumentException("bad value of readlog");
            }
        }

        int count = readLogMapper.addReadLog(userId, readLogs);
        restoreReadLog(userId); //结算统计不能以readLog表为依据
        return count;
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

    public void transferReadLogs(long fromUserId, long toUserId, long beforeTime) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("UserId", fromUserId);
        sqlQuery.andLessThan("CreateTime", beforeTime).orderDesc("CreateTime");

        for (int page = 0; ; page++) {
            List<ReadLog> readLogs = readLogMapper.selectList(sqlQuery.pageQuery(page, 1000, false));
            if (readLogs.isEmpty()) {
                break;
            }

            for (ReadLog readLog : readLogs) {
                readLog.setUserId(toUserId);
            }
            readLogMapper.addReadLog(toUserId, readLogs);

            if (readLogs.size() < 1000) {
                break;
            }
        }
    }
}
