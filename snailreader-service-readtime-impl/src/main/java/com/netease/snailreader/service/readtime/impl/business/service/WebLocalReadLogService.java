package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLog2StaisMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogIntegerMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogLongLongPairMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogLongMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogStringMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.WebReadLog2StaisMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.WebReadLogIntegerMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.WebReadLogLongLongPairMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.WebReadLogLongMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.WebReadLogMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.WebReadLogStringMapper;

/**
 * @author baizhichao
 */
@Service
public class WebLocalReadLogService extends AbstractReadLogService {

    @Autowired
    private WebReadLogMapper readLogMapper;

    @Autowired
    private WebReadLogLongLongPairMapper readLogLongLongPairMapper;

    @Autowired
    private WebReadLogStringMapper readLogStringMapper;

    @Autowired
    private WebReadLogIntegerMapper readLogIntegerMapper;

    @Autowired
    private WebReadLogLongMapper readLogLongMapper;

    @Autowired
    private WebReadLog2StaisMapper readLog2StaisMapper;

    @Override
    ReadLogMapper getReadLogMapper() {
        return readLogMapper;
    }

    @Override
    ReadLogLongLongPairMapper getReadLogLongLongPairMapper() {
        return readLogLongLongPairMapper;
    }

    @Override
    ReadLogStringMapper getReadLogStringMapper() {
        return readLogStringMapper;
    }

    @Override
    ReadLogIntegerMapper getReadLogIntegerMapper() {
        return readLogIntegerMapper;
    }

    @Override
    ReadLogLongMapper getReadLogLongMapper() {
        return readLogLongMapper;
    }

    @Override
    ReadLog2StaisMapper getReadLog2StaisMapper() {
        return readLog2StaisMapper;
    }

    @Override
    public Map<Long, Integer> getFreeReadTimes(SqlQuery sqlQuery) {
        return new HashMap<>();
    }
}
