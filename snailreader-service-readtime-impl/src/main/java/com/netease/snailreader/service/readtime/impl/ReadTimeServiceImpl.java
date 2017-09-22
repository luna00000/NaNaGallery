package com.netease.snailreader.service.readtime.impl;

import java.util.Collection;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.ReadTimeService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.business.facade.ReadTimeFacade;
import com.netease.snailreader.service.readtime.impl.business.service.ExpireReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeType;
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;

/**
 * @author baizhichao
 */
@Service
public class ReadTimeServiceImpl implements ReadTimeService {

    @Autowired
    private LocalReadTimeService localReadTimeService;

    @Autowired
    private ExpireReadTimeService expireReadTimeService;

    @Autowired
    private ReadDataAdapter readDataAdapter;

    @Autowired
    private ReadTimeFacade readTimeFacade;

    @Override
    public void addCountDownReadTime(long userId, int gainTimes, int gainWay, long nowTime, String relatedId,
                                     String platform, String deviceId, long startTime,
                                     long endTime) throws ReadTimeServiceException {
        ReadTime readTime = ReadTime
                .newInstance(userId, platform, deviceId, nowTime, gainWay, ReadTimeType.COUNT_DOWN, relatedId,
                             gainTimes, startTime, endTime);
        localReadTimeService.addReadTime(readTime);
    }

    @Override
    public void addDeadLineReadTime(long userId, int days, int gainWay, long nowTime, String relatedId, String platform,
                                    String deviceId) throws ReadTimeServiceException {
        readTimeFacade.addDeadLineReadTime(userId, days, gainWay, nowTime, relatedId, platform, deviceId);
    }

    @Override
    public int getCountDownReadTime(long userId, long nowTime) throws ReadTimeServiceException {
        return localReadTimeService.getCountDownReadTimes(userId, nowTime);
    }

    @Override
    public long getDeadLineReadTime(long userId) throws ReadTimeServiceException {
        return expireReadTimeService.getExpireReadTime(userId);
    }

    @Override
    public Map<Long, Long> getDeadLineReadTime(Collection<Long> userIds) throws ReadTimeServiceException {
        return expireReadTimeService.getExpireReadTimes(userIds);
    }

    @Override
    public int getLeftDayReadTimes(long userId, long nowTime) throws ReadTimeServiceException {
        return readDataAdapter.getLeftDayReadTimes(userId, nowTime);
    }

    @Override
    public int getDayReadWords(long userId, long nowTime) throws ReadTimeServiceException {
        return readDataAdapter.addDayReadWords(userId, nowTime, 0);
    }

    @Override
    public int getTotalReadTimes(long userId) throws ReadTimeServiceException {
        return readDataAdapter.getTotalReadTimes(userId);
    }
}
