package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadLogStatisMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * @author baizhichao
 */
@Service
public class ReadLogStatisService {

    @Autowired
    private ReadLogStatisMapper readLogStatisMapper;

    @Transactional(rollbackFor = Exception.class)
    public void addStatis(List<ReadLogStatis> statises) {
        readLogStatisMapper.addStatis(statises);
    }

    public int sumEffectiveReadTimes(SqlQuery sqlQuery) {
        Integer result = readLogStatisMapper.sumEffectiveReadTimes(sqlQuery);
        return result == null ? 0 : result;
    }
}
