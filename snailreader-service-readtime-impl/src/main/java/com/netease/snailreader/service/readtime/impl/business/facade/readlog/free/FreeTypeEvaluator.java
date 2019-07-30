package com.netease.snailreader.service.readtime.impl.business.facade.readlog.free;

import java.util.List;

import com.netease.snailreader.service.readtime.api.entity.ReadLogResult;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;

/**
 * @author baizhichao
 */
public interface FreeTypeEvaluator {

    void evaluate(long userId, List<ReadLog> readLogs, ClientInfo clientInfo, String clientIp, ReadLogResult result);
}
