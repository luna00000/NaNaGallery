package com.netease.snailreader.service.readtime.impl.business.facade.readlog;

import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableList;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.business.adapter.WebReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;

/**
 * Created On 05/29 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
class ClearCacheReadLogPostProcessor extends AbstractReadLogPostProcessor {

    @Autowired
    private ReadDataAdapter readDataAdapter;

    @Autowired
    private WebReadDataAdapter webReadDataAdapter;

    @Override
    public boolean isAsync() {
        return false;
    }

    @Override
    public void process(long userId, ImmutableList<ReadLog> readLogs, ClientInfo clientInfo) {
        long time = System.currentTimeMillis();
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;
        int addDayReadWords = 0;//今日阅读字数
        int addDayReadTimes = 0;//今日阅读时长
        int addDayFreeReadTimes = 0;//今日免费阅读时长
        for (ReadLog readLog : readLogs) {
            if (dayZeroTime <= readLog.getStartTime() && readLog.getStartTime() < dayEndTime) {
                addDayReadWords += readLog.getReadWords();
                addDayReadTimes += readLog.getReadTimes();
                if (readLog.getFree().isFree()) {
                    addDayFreeReadTimes += readLog.getReadTimes();
                }
            }
        }

        if (addDayReadWords > 0) {
            readDataAdapter.removeDayReadWordsCache(userId, time);
        }
        if (addDayReadTimes > 0) {
            readDataAdapter.removeDayReadTimesCache(userId, time);
        }
        if (addDayFreeReadTimes > 0) {
            readDataAdapter.removeDayFreeReadTimesCache(userId, time);
        }
    }

    @Override
    public void processWeb(long userId, ImmutableList<ReadLog> readLogs) {
        long time = System.currentTimeMillis();
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;
        int addDayReadWords = 0;//今日阅读字数
        int addDayReadTimes = 0;//今日阅读时长
        for (ReadLog readLog : readLogs) {
            if (dayZeroTime <= readLog.getStartTime() && readLog.getStartTime() < dayEndTime) {
                addDayReadWords += readLog.getReadWords();
                addDayReadTimes += readLog.getReadTimes();
            }
        }

        if (addDayReadWords > 0) {
            webReadDataAdapter.removeDayReadWordsCache(userId, time);
        }
        if (addDayReadTimes > 0) {
            webReadDataAdapter.removeDayReadTimesCache(userId, time);
        }
    }
}
