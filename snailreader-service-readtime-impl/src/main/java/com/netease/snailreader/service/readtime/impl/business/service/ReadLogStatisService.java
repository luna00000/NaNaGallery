package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogStatisIntegerMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogStatisMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * @author baizhichao
 */
@Service
public class ReadLogStatisService {

    @Autowired
    private ReadLogStatisMapper readLogStatisMapper;

    @Autowired
    private ReadLogStatisIntegerMapper readLogStatisIntegerMapper;

    private static final SqlInsert SQL_INSERT = new SqlInsert().mappingAllFields(ReadLogStatis.class)
                                                               .mappingLiteral("id", "seq").onDuplicatedKey()
                                                               .updateValues("ReadTimes", "EffectiveReadTimes",
                                                                             "ReadWords");

    @Transactional(rollbackFor = Exception.class)
    public void addStatis(List<ReadLogStatis> statises) {
        readLogStatisMapper.insertCollection(SQL_INSERT, statises);
    }

    public ReadLogStatis getBookStatis(long bookId, int dayTime) {
        SqlQuery sqlQuery = new SqlQuery().columns("BookId", "DayTime", "sum(ReadTimes) as ReadTimes",
                                                   "sum(EffectiveReadTimes) as EffectiveReadTimes",
                                                   "sum(ReadWords) as ReadWords");
        sqlQuery.whereEquals("BookId", bookId).andEquals("DayTime", dayTime);
        sqlQuery.groupBy("BookId", "DayTime");
        return readLogStatisMapper.partiallySelectOne(sqlQuery);
    }

    public int sumReadTimes(SqlQuery sqlQuery) {
        sqlQuery.columns("sum(ReadTimes)");
        Integer result = readLogStatisIntegerMapper.partiallySelectOne(sqlQuery);
        return result == null ? 0 : result;
    }
}
