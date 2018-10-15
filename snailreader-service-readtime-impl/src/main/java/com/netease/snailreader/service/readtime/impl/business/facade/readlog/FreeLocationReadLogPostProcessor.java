package com.netease.snailreader.service.readtime.impl.business.facade.readlog;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableList;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.business.service.freelocation.FreeLocationStatisService;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.entity.free.FreeLocationStatis;

@Service
public class FreeLocationReadLogPostProcessor extends AbstractReadLogPostProcessor {

    @Autowired
    private FreeLocationStatisService freeLocationStatisService;

    @Override
    public boolean isAsync() {
        return true;
    }

    @Override
    public void process(long userId, ImmutableList<ReadLog> readLogs, ClientInfo clientInfo) {

        freeLocationStatisService.addOrUpdate(buildFreeLogs(userId, readLogs));
    }

    private List<FreeLocationStatis> buildFreeLogs(long userId, Collection<ReadLog> readLogs) {

        if (CollectionUtils.isEmpty(readLogs)) {
            return Collections.emptyList();
        }
        long time = System.currentTimeMillis();
        List<FreeLocationStatis> freeLogs = new ArrayList<FreeLocationStatis>();
        for (ReadLog readLog : readLogs) {
            if (readLog.getFreeLocationId() <= 0) {
                continue;
            }
            FreeLocationStatis freeLog = new FreeLocationStatis();
            freeLog.setEffectiveReadTimes(readLog.getEffectiveReadTimes());
            freeLog.setFreeLocationId(readLog.getFreeLocationId());
            freeLog.setReadTimes(readLog.getReadTimes());
            freeLog.setReadWords(readLog.getReadWords());
            freeLog.setUserId(userId);
            freeLog.setCreateTime(time);
            freeLog.setDayTime(DateUtil.getIntDate(readLog.getCreateTime()));
            freeLogs.add(freeLog);
        }
        return freeLogs;
    }
}
