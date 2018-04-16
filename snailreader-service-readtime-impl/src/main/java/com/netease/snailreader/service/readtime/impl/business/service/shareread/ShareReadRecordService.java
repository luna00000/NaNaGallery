package com.netease.snailreader.service.readtime.impl.business.service.shareread;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    public Map<Long, ShareReadRecord> getEffectiveRecordMap(long userId, Collection<Long> bookIds) {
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
}
