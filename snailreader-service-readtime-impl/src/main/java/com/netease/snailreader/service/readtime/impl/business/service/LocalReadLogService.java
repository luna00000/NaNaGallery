package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLog2StaisMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogIntegerMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogLongLongPairMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogLongMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogStringMapper;

/**
 * @author baizhichao
 */
@Service
public class LocalReadLogService extends AbstractReadLogService {

    @Autowired
    private ReadLogMapper readLogMapper;

    @Autowired
    private ReadLogLongLongPairMapper readLogLongLongPairMapper;

    @Autowired
    private ReadLogStringMapper readLogStringMapper;

    @Autowired
    private ReadLogIntegerMapper readLogIntegerMapper;

    @Autowired
    private ReadLogLongMapper readLogLongMapper;

    @Autowired
    private ReadLog2StaisMapper readLog2StaisMapper;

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
}
