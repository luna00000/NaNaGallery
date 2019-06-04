package com.netease.snailreader.service.readtime.impl.business.service.shareread;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.dao.mapper.shareread.ShareReadRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.shareread.ShareReadRecord;

/**
 * Created On 03/14 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
public class ShareReadRecordService {

    @Autowired
    private ShareReadRecordMapper shareReadRecordMapper;

    /**
     * bookId - ShareReadRecord Map
     */
    public Map<Long, ShareReadRecord> getEffectiveRecordMap(long userId, Collection<Long> bookIds) {
        if (CollectionUtils.isEmpty(bookIds)) {
            return Collections.emptyMap();
        }
        long time = System.currentTimeMillis();
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("userId", userId).andIn("bookId", bookIds).andEquals("endTime", 0);
        sqlQuery.andLessThanEquals("startTime", time);
        List<ShareReadRecord> records = shareReadRecordMapper.partiallySelectListNoLimit(sqlQuery);
        Map<Long, ShareReadRecord> recordMap = new HashMap<>();
        for (ShareReadRecord record : records) {
            recordMap.put(record.getBookId(), record);
        }
        return recordMap;
    }

    /**
     * shareReadId - ShareReadRecord Map
     */
    public Map<Long, ShareReadRecord> getRecordMap(long userId, Collection<Long> shareReadIds) {
        if (CollectionUtils.isEmpty(shareReadIds)) {
            return Collections.emptyMap();
        }
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("userId", userId).andIn("shareReadId", shareReadIds).andEquals("status", 0)
                .andLessThanEquals("startTime", System.currentTimeMillis());
        List<ShareReadRecord> records = shareReadRecordMapper.partiallySelectListNoLimit(sqlQuery);
        Map<Long, ShareReadRecord> recordMap = new HashMap<>();
        for (ShareReadRecord record : records) {
            recordMap.put(record.getShareReadId(), record);
        }
        return recordMap;
    }
}
