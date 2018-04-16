package com.netease.snailreader.service.readtime.impl.business.service.shareread;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.dao.mapper.shareread.ShareReadDataMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.entity.shareread.ShareReadRecord;

/**
 * Created On 03/14 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
public class ShareReadDataService {

    @Autowired
    private ShareReadDataMapper shareReadDataMapper;

    public void addReadLog(ShareReadRecord record, ReadLog readLog) {
        SqlUpdate sqlUpdate = new SqlUpdate();
        sqlUpdate.setLiteral("readTimes", "readTimes + " + readLog.getReadTimes())
                 .setLiteral("effectiveReadTimes", "effectiveReadTimes + " + readLog.getEffectiveReadTimes())
                 .setLiteral("readWords", "readWords + " + readLog.getReadWords());
        sqlUpdate.whereEquals("shareReadId", record.getShareReadId()).andEquals("userId", record.getUserId());
        shareReadDataMapper.update(sqlUpdate, null);
    }
}
