package com.netease.snailreader.service.readtime.impl;

import org.apache.dubbo.config.annotation.Service;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.service.readtime.api.WebReadTimeService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.adapter.WebReadDataAdapter;

/**
 * @author baizhichao
 */
@Service
public class WebReadTimeServiceImpl implements WebReadTimeService {

    @Autowired
    private WebReadDataAdapter readDataAdapter;

    @Override
    public int getDayReadWords(long userId, long nowTime) throws ReadTimeServiceException {
        return readDataAdapter.getDayReadWords(userId, nowTime);
    }

    @Override
    public int getDayReadTimes(long userId, long nowTime) throws ReadTimeServiceException {
        return readDataAdapter.getDayReadTimes(userId, nowTime);
    }

    @Override
    public int getTotalReadTimes(long userId) throws ReadTimeServiceException {
        return readDataAdapter.getTotalReadTimes(userId);
    }

    @Override
    public int getDayBookReadTimes(long userId, long bookId, int dayTime) {
        return readDataAdapter.getDayBookReadTimes(userId, bookId, dayTime);
    }
}
