package com.netease.snailreader.service.readtime.impl.business.facade.readlog.free;

import java.util.ArrayList;
import java.util.List;

import com.netease.snailreader.service.readtime.api.entity.ReadLogResult;
import com.netease.snailreader.service.readtime.impl.constant.ReadFreeType;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;

/**
 * @author baizhichao
 */
public abstract class AbstractFreeTypeEvaluator implements FreeTypeEvaluator {

    @Override
    public void evaluate(long userId, List<ReadLog> readLogs, ClientInfo clientInfo, String clientIp,
                         ReadLogResult result) {
        List<ReadLog> evaluateList = new ArrayList<>(readLogs.size());
        for (ReadLog readLog : readLogs) {
            if (readLog.getFree() == ReadFreeType.NON_FREE) {
                evaluateList.add(readLog);
            }
        }

        if (!evaluateList.isEmpty()) {
            evaluateInternal(userId, evaluateList, clientInfo, clientIp, result);
        }
    }

    protected abstract void evaluateInternal(long userId, List<ReadLog> readLogs, ClientInfo clientInfo,
                                             String clientIp, ReadLogResult result);
}
