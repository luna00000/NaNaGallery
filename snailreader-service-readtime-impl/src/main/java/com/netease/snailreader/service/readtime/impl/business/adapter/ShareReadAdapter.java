package com.netease.snailreader.service.readtime.impl.business.adapter;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.business.service.shareread.ShareReadDataService;
import com.netease.snailreader.service.readtime.impl.business.service.shareread.ShareReadRecordService;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.entity.shareread.ShareReadRecord;

/**
 * Created On 03/14 2018
 *
 * @author hzpengjunjian@corp.neteasec.com
 */
@Service
public class ShareReadAdapter {

    private static final Logger logger = LoggerFactory.getLogger("SHARE_READ");

    @Autowired
    private ShareReadRecordService shareReadRecordService;

    @Autowired
    private ShareReadDataService shareReadDataService;

    public void addReadLogs(long userId, List<ReadLog> readLogs) {
        Set<Long> bookIds = new HashSet<>();
        Set<Long> shareReadIds = new HashSet<>();
        for (ReadLog readLog : readLogs) {
            if (readLog.getShareReadId() > 0) {
                shareReadIds.add(readLog.getShareReadId());
            } else {
                bookIds.add(readLog.getBookId());
            }
        }
        Map<Long, ShareReadRecord> shareReadRecordMap = shareReadRecordService.getRecordMap(userId, shareReadIds);
        Map<Long, ShareReadRecord> bookShareReadRecordMap = shareReadRecordService
                .getEffectiveRecordMap(userId, bookIds);

        if (shareReadRecordMap.isEmpty() && bookShareReadRecordMap.isEmpty()) {
            return;
        }

        for (ReadLog readLog : readLogs) {
            ShareReadRecord shareReadRecord;
            if (readLog.getShareReadId() > 0) {
                shareReadRecord = shareReadRecordMap.get(readLog.getShareReadId());
            } else {
                shareReadRecord = bookShareReadRecordMap.get(readLog.getBookId());
            }
            if (shareReadRecord != null) {
                shareReadDataService.addReadLog(shareReadRecord, readLog);
            }
        }
    }
}
