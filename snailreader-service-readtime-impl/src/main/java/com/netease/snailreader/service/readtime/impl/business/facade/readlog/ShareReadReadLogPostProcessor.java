package com.netease.snailreader.service.readtime.impl.business.facade.readlog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableList;
import com.netease.snailreader.service.readtime.impl.business.adapter.ShareReadAdapter;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;

/**
 * Created On 05/29 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
class ShareReadReadLogPostProcessor extends AbstractReadLogPostProcessor {

    @Autowired
    private ShareReadAdapter shareReadAdapter;

    @Override
    public boolean isAsync() {
        return true;
    }

    @Override
    public void process(long userId, ImmutableList<ReadLog> readLogs, ClientInfo clientInfo) {
        shareReadAdapter.addReadLogs(userId, readLogs);
    }

    @Override
    public void processWeb(long userId, ImmutableList<ReadLog> readLogs) {
        shareReadAdapter.addReadLogs(userId, readLogs);
    }
}
