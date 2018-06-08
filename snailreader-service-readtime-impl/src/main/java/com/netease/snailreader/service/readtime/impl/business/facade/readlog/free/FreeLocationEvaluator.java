package com.netease.snailreader.service.readtime.impl.business.facade.readlog.free;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.constant.ReadFreeType;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;

/**
 * @author baizhichao
 */
@Service
@Order(10)
public class FreeLocationEvaluator extends AbstractFreeTypeEvaluator {

    @Autowired
    private ReadDataAdapter readDataAdapter;

    @Override
    protected void evaluateInternal(long userId, List<ReadLog> readLogs, ClientInfo clientInfo) {
        for (ReadLog readLog : readLogs) {
            if (readDataAdapter.isFree(readLog)) {
                readLog.setFree(ReadFreeType.LOCATION_FREE);
            }
        }
    }
}
