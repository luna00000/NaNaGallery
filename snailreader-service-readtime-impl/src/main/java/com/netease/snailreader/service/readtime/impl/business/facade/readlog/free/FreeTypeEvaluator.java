package com.netease.snailreader.service.readtime.impl.business.facade.readlog.free;

import java.util.List;
import java.util.Map;

import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;

/**
 * @author baizhichao
 */
public interface FreeTypeEvaluator {

    void evaluate(long userId, List<ReadLog> readLogs, ClientInfo clientInfo, Map<String, Object> result);
}
