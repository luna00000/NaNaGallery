package com.netease.snailreader.service.readtime.impl.business.facade.readlog;

import com.google.common.collect.ImmutableList;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;

/**
 * @author baizhichao
 */
public abstract class AbstractReadLogPostProcessor implements ReadLogPostProcessor {

    @Override
    public boolean isAsync() {
        return false;
    }

    @Override
    public void process(long userId, ImmutableList<ReadLog> readLogs, ClientInfo clientInfo) {
    }

    @Override
    public void processWeb(long userId, ImmutableList<ReadLog> readLogs) {
    }
}
