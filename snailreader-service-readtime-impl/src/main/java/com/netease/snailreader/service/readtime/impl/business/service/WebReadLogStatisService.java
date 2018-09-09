package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogStatisIntegerMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.ReadLogStatisMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.WebReadLogStatisIntegerMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.WebReadLogStatisMapper;

/**
 * @author baizhichao
 */
@Service
public class WebReadLogStatisService extends AbstractReadLogStatisService {

    @Autowired
    private WebReadLogStatisMapper readLogStatisMapper;

    @Autowired
    private WebReadLogStatisIntegerMapper readLogStatisIntegerMapper;

    @Override
    ReadLogStatisMapper getReadLogStatisMapper() {
        return readLogStatisMapper;
    }

    @Override
    ReadLogStatisIntegerMapper getReadLogStatisIntegerMapper() {
        return readLogStatisIntegerMapper;
    }
}
