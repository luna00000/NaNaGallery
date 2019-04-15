package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogStatisIntegerMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogStatisMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.WebReadLogStatisIntegerMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.WebReadLogStatisMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * @author baizhichao
 */
@Service
public class WebReadLogStatisService extends AbstractReadLogStatisService {

    @Autowired
    private WebReadLogStatisMapper readLogStatisMapper;

    @Autowired
    private WebReadLogStatisIntegerMapper readLogStatisIntegerMapper;

    private static final SqlInsert SQL_INSERT = new SqlInsert().mappingAllFields(ReadLogStatis.class, "freeReadTimes")
                                                               .mappingLiteral("id", "seq").onDuplicatedKey()
                                                               .updateValues("ReadTimes", "EffectiveReadTimes",
                                                                             "ReadWords");

    @Override
    ReadLogStatisMapper getReadLogStatisMapper() {
        return readLogStatisMapper;
    }

    @Override
    ReadLogStatisIntegerMapper getReadLogStatisIntegerMapper() {
        return readLogStatisIntegerMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addStatis(List<ReadLogStatis> statises) {
        getReadLogStatisMapper().insertCollection(SQL_INSERT, statises);
    }
}
