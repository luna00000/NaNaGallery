package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.message.SendMessage;
import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLoglegacyMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogLegacy;

/**
 * @author baizhichao
 */
@Service
public class ReadLogLegacyService {

    @Autowired
    private ReadLoglegacyMapper readLoglegacyMapper;

    SqlInsert sqlInsert = new SqlInsert().mappingAllFields(ReadLogLegacy.class);

    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE, routingKey = "legacyReadTime.add", body = "#userId")
    public void add(long userId, int totalReadTimes, int freeReadTimes, long fromUserId) {
        ReadLogLegacy readLogLegacy = new ReadLogLegacy();
        readLogLegacy.setUserId(userId);
        readLogLegacy.setTotalReadTimes(totalReadTimes);
        readLogLegacy.setFreeReadTimes(freeReadTimes);
        readLogLegacy.setFromUserId(fromUserId);
        readLogLegacy.setCreateTime(System.currentTimeMillis());
        readLoglegacyMapper.insertOne(sqlInsert, readLogLegacy);
    }

    public int getTotalReadTimes(long userId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId);
        ReadLogLegacy readLogLegacy = readLoglegacyMapper.selectOne(sqlQuery);
        return readLogLegacy == null ? 0 : (int) readLogLegacy.getTotalReadTimes();
    }

    public int count(SqlQuery sqlQuery) {
        return readLoglegacyMapper.count(sqlQuery);
    }
}
