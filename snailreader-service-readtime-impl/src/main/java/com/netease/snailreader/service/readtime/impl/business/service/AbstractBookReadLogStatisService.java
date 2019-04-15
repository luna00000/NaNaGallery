package com.netease.snailreader.service.readtime.impl.business.service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.BookReadLogStatisMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * Created On 01/09 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
public abstract class AbstractBookReadLogStatisService {

    abstract BookReadLogStatisMapper getBookReadLogStatisMapper();

    private static final SqlInsert SQL_INSERT = new SqlInsert()
            .mappingAllFields(ReadLogStatis.class, "userId", "categoryId", "gainCoinReadTimes")
            .mappingLiteral("id", "seq").onDuplicatedKey().updateValues("ReadTimes", "EffectiveReadTimes", "ReadWords");

    public void addOrUpdate(ReadLogStatis readLogStatis) {
        readLogStatis.setCreateTime(System.currentTimeMillis());
        getBookReadLogStatisMapper().insertOne(SQL_INSERT, readLogStatis);
    }
}
