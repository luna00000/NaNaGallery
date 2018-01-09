package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.service.readtime.impl.dao.mapper.BookReadLogStatisMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * Created On 01/09 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
public class BookReadLogStatisService {

    @Autowired
    private BookReadLogStatisMapper bookReadLogStatisMapper;

    private static final SqlInsert SQL_INSERT = new SqlInsert().mappingAllFields(ReadLogStatis.class, "userId")
                                                               .mappingLiteral("id", "seq").onDuplicatedKey()
                                                               .updateValues("ReadTimes", "EffectiveReadTimes",
                                                                             "ReadWords");

    public void addOrUpdate(ReadLogStatis readLogStatis) {
        readLogStatis.setCreateTime(System.currentTimeMillis());
        bookReadLogStatisMapper.insertOne(SQL_INSERT, readLogStatis);
    }
}
