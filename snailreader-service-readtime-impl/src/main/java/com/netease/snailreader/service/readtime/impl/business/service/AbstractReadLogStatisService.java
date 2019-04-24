package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;
import java.util.Set;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogStatisIntegerMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogStatisMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * @author baizhichao
 */
public abstract class AbstractReadLogStatisService {

    abstract ReadLogStatisMapper getReadLogStatisMapper();

    abstract ReadLogStatisIntegerMapper getReadLogStatisIntegerMapper();

    public abstract void addStatis(List<ReadLogStatis> statises);

    public ReadLogStatis getBookStatis(long bookId, int dayTime) {
        SqlQuery sqlQuery = new SqlQuery().columns("BookId", "DayTime", "sum(ReadTimes) as ReadTimes",
                                                   "sum(EffectiveReadTimes) as EffectiveReadTimes",
                                                   "sum(ReadWords) as ReadWords");
        sqlQuery.whereEquals("BookId", bookId).andEquals("DayTime", dayTime);
        sqlQuery.groupBy("BookId", "DayTime");
        return getReadLogStatisMapper().partiallySelectOne(sqlQuery);
    }

    public int sumReadTimes(SqlQuery sqlQuery) {
        sqlQuery.columns("sum(ReadTimes)");
        Integer result = getReadLogStatisIntegerMapper().partiallySelectOne(sqlQuery);
        return result == null ? 0 : result;
    }

    public int sumFreeReadTimes(SqlQuery sqlQuery) {
        sqlQuery.columns("sum(FreeReadTimes)");
        Integer result = getReadLogStatisIntegerMapper().partiallySelectOne(sqlQuery);
        return result == null ? 0 : result;
    }

    public List<ReadLogStatis> getRecentBookStatis(Set<Long> bookIds, long userId, int readTimes, int dayTime) {
        SqlQuery sqlQuery = new SqlQuery().columns("BookId", "sum(ReadTimes) as ReadTimes", "max(DayTime) as DayTime");
        sqlQuery.whereEquals("UserId", userId).andIn("BookId", bookIds, true).groupBy("BookId").having()
                .whereGreaterThanEquals("ReadTimes", readTimes).andGreaterThanEquals("DayTime", dayTime)
                .orderDesc("DayTime");
        return getReadLogStatisMapper().partiallySelectListNoLimit(sqlQuery);
    }
}
