package com.netease.snailreader.service.readtime.impl.business.facade.readlog.free;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.entity.ReadLogResult;
import com.netease.snailreader.service.readtime.impl.business.service.BookExchangeService;
import com.netease.snailreader.service.readtime.impl.constant.ReadFreeType;
import com.netease.snailreader.service.readtime.impl.entity.BookExchangeRecord;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;

/**
 * @author baizhichao
 */
@Service
@Order(20)
public class ExchangeBookEvaluator extends AbstractFreeTypeEvaluator {

    @Autowired
    private BookExchangeService bookExchangeService;

    @Override
    protected void evaluateInternal(long userId, List<ReadLog> readLogs, ClientInfo clientInfo, String clientIp,
                                    ReadLogResult result) {
        Set<Long> bookIds = new HashSet<>(readLogs.size());
        for (ReadLog readLog : readLogs) {
            bookIds.add(readLog.getBookId());
        }

        Map<Long, BookExchangeRecord> recordMap = bookExchangeService.getRecordMap(userId, bookIds);
        for (ReadLog readLog : readLogs) {
            BookExchangeRecord record = recordMap.get(readLog.getBookId());
            if (record != null && readLog.getStartTime() >= record.getCreateTime()) {
                readLog.setFree(ReadFreeType.EXCHANGE_FREE);
            }
        }
    }
}
