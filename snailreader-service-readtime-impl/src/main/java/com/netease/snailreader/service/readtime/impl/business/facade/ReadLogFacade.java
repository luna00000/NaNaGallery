package com.netease.snailreader.service.readtime.impl.business.facade;

import java.util.Collection;
import java.util.Iterator;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadLogService;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.util.JacksonUtil;

/**
 * @author baizhichao
 */
@Service
public class ReadLogFacade {

    private static final Logger logger = LoggerFactory.getLogger(ReadLogFacade.class);

    @Autowired
    private LocalReadLogService localReadLogService;

    @Autowired
    private ReadDataAdapter readDataAdapter;

    @Transactional(rollbackFor = Exception.class)
    public void addReadLog(long userId, Collection<ReadLog> readLogs) {
        if (CollectionUtils.isEmpty(readLogs)) {
            return;
        }

        long time = System.currentTimeMillis();
        int addDayReadWords = 0;
        int addDayReadTimes = 0;
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;
        for (Iterator<ReadLog> it = readLogs.iterator(); it.hasNext(); ) {
            ReadLog readLog = it.next();
            if (!readLog.validate()) {
                logger.warn("invalidate readlog, userId:{}, readlog:{}", userId, JacksonUtil.toString(readLog));
                it.remove();
                continue;
            }

            if (dayZeroTime <= readLog.getStartTime() && readLog.getStartTime() < dayEndTime) {
                addDayReadWords += readLog.getReadWords();
                addDayReadTimes += readLog.getReadTimes();
            }

            if (readLog.getEffectiveReadTimes() == null) {
                readLog.setEffectiveReadTimes(readLog.getReadTimes());
            }
        }

        try {
            readDataAdapter.addDayReadWords(userId, time, addDayReadWords);
            readDataAdapter.addUsedDayReadTimes(userId, time, addDayReadTimes);
            localReadLogService.addReadLog(userId, readLogs);
        } catch (Exception e) {
            readDataAdapter.removeDayReadWordsCache(userId, time);
            readDataAdapter.removeUsedDayReadTimesCache(userId, time);
            throw e;
        }
    }
}
