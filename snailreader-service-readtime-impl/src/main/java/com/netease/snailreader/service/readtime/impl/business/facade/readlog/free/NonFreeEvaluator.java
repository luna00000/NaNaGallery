package com.netease.snailreader.service.readtime.impl.business.facade.readlog.free;

import java.util.List;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.constant.ReadFreeType;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;

/**
 * @author baizhichao
 */
@Service
@Order
public class NonFreeEvaluator extends AbstractFreeTypeEvaluator {

    @Override
    protected void evaluateInternal(long userId, List<ReadLog> readLogs, ClientInfo clientInfo) {
        for (ReadLog readLog : readLogs) {
            if (readLog.getFree() == null) {
                readLog.setFree(ReadFreeType.NON_FREE);
            }
        }
    }
}
