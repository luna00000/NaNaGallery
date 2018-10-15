package com.netease.snailreader.service.readtime.impl.business.facade.readlog;

import com.google.common.collect.ImmutableList;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;

/**
 * Created On 05/29 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
public interface ReadLogPostProcessor {

    boolean isAsync();

    void process(long userId, ImmutableList<ReadLog> readLogs, ClientInfo clientInfo);

    void processWeb(long userId, ImmutableList<ReadLog> readLogs);
}
