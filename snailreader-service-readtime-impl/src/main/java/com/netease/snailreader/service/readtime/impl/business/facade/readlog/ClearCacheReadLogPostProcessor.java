package com.netease.snailreader.service.readtime.impl.business.facade.readlog;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableList;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.business.service.BookExchangeService;
import com.netease.snailreader.service.readtime.impl.entity.BookExchangeRecord;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;

/**
 * Created On 05/29 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
class ClearCacheReadLogPostProcessor implements ReadLogPostProcessor {

    @Autowired
    private BookExchangeService bookExchangeService;

    @Autowired
    private ReadDataAdapter readDataAdapter;

    @Override
    public boolean isAsync() {
        return true;
    }

    @Override
    public void process(long userId, ImmutableList<ReadLog> readLogs, ClientInfo clientInfo) {
        Set<Long> bookIds = new HashSet<>(readLogs.size());
        long time = System.currentTimeMillis();
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;
        int addDayReadWords = 0;//今日阅读字数
        int addDayReadTimes = 0;//今日阅读时长
        int addDayExchangedReadTimes = 0;//今日兑换书籍阅读时长(不包括免费)
        int addDayFreeReadTimes = 0;//今日免费阅读时长
        for (ReadLog readLog : readLogs) {
            if (dayZeroTime <= readLog.getStartTime() && readLog.getStartTime() < dayEndTime) {
                addDayReadWords += readLog.getReadWords();
                addDayReadTimes += readLog.getReadTimes();
                if (readDataAdapter.isFree(readLog)) {
                    addDayFreeReadTimes += readLog.getReadTimes();
                } else {
                    bookIds.add(readLog.getBookId());
                }
            }
        }

        if (!bookIds.isEmpty()) {
            Map<Long, BookExchangeRecord> recordMap = bookExchangeService.getRecordMap(userId, bookIds);
            for (ReadLog readLog : readLogs) {
                BookExchangeRecord record = recordMap.get(readLog.getBookId());
                if (record != null && readLog.getStartTime() >= record.getCreateTime()) {
                    addDayExchangedReadTimes += readLog.getReadTimes();
                }
            }
        }

        if (addDayReadWords > 0) {
            readDataAdapter.removeDayReadWordsCache(userId, time);
        }
        if (addDayReadTimes > 0) {
            readDataAdapter.removeDayReadTimesCache(userId, time);
        }
        if (addDayExchangedReadTimes > 0) {
            readDataAdapter.removeDayExchangedReadTimesCache(userId, time);
        }
        if (addDayFreeReadTimes > 0) {
            readDataAdapter.removeDayFreeReadTimesCache(userId, time);
        }
    }
}
