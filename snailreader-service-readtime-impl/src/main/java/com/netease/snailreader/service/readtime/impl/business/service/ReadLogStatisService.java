package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogStatisIntegerMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogStatisMapper;

/**
 * @author baizhichao
 */
@Service
public class ReadLogStatisService extends AbstractReadLogStatisService {

    @Autowired
    private ReadLogStatisMapper readLogStatisMapper;

    @Autowired
    private ReadLogStatisIntegerMapper readLogStatisIntegerMapper;

    @Override
    ReadLogStatisMapper getReadLogStatisMapper() {
        return readLogStatisMapper;
    }

    @Override
    ReadLogStatisIntegerMapper getReadLogStatisIntegerMapper() {
        return readLogStatisIntegerMapper;
    }
}
