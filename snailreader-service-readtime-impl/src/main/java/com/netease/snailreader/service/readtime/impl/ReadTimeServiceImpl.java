package com.netease.snailreader.service.readtime.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.ReadTimeService;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.business.facade.ReadTimeFacade;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeType;
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;

/**
 * @author baizhichao
 */
@Service
public class ReadTimeServiceImpl implements ReadTimeService {

    @Autowired
    private ReadTimeGoodService readTimeGoodService;

    @Autowired
    private LocalReadTimeService localReadTimeService;

    @Autowired
    private ReadDataAdapter readDataAdapter;

    @Autowired
    private ReadTimeFacade readTimeFacade;

    @Override
    public List<ReadTimeGood> getGoods() throws ReadTimeServiceException {
        return readTimeGoodService.getGoods();
    }

    @Override
    public ReadTimeGood getGood(long goodId) throws ReadTimeServiceException {
        return readTimeGoodService.getGood(goodId);
    }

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
        readTimeFacade.addReadTime(userId, days, gainWay, nowTime, relatedId, platform, deviceId);
    }

    @Override
    public int getCountDownReadTime(long userId, long nowTime, Boolean app) throws ReadTimeServiceException {
        return localReadTimeService.getCountDownReadTimes(userId, nowTime, app);
    }

    @Override
    public long getDeadLineReadTime(long userId, Boolean app) throws ReadTimeServiceException {
        return localReadTimeService.getDeadLineReadTime(userId, app, true);
    }

    @Override
    public int getLeftDayReadTimes(long userId, long nowTime) throws ReadTimeServiceException {
        return readDataAdapter.getLeftDayReadTimes(userId, nowTime);
    }

    @Override
    public int getDayReadWords(long userId, long nowTime) throws ReadTimeServiceException {
        return readDataAdapter.addDayReadWords(userId, nowTime, 0);
    }
}
