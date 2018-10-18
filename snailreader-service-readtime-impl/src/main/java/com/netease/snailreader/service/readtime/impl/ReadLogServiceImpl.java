package com.netease.snailreader.service.readtime.impl;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.ReadLogService;
import com.netease.snailreader.service.readtime.api.entity.ReadLogResult;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.facade.ReadLogFacade;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;

/**
 * @author baizhichao
 */
@Service
public class ReadLogServiceImpl implements ReadLogService {

    @Autowired
    private ReadLogFacade readLogFacade;

    @Override
    public void addReadLog(long userId, String readLogs) throws ReadTimeServiceException {
        this.addReadLogV2(userId, readLogs, null);
    }

    @Override
    public void addReadLogV2(long userId, String readLogs,
                             Map<String, Object> extraMap) throws ReadTimeServiceException {
        this.addReadLogV3(userId, readLogs, extraMap);
    }

    @Override
    public ReadLogResult addReadLogV3(long userId, String readLogs,
                                      Map<String, Object> extraMap) throws ReadTimeServiceException {
        if (extraMap == null) {
            extraMap = new HashMap<>();
        }

        ClientInfo clientInfo = null;
        Object obj = extraMap.get("clientInfo");
        if (obj != null) {
            clientInfo = JacksonUtil.convertValue(obj, ClientInfo.class);
        }

        List<ReadLog> readLogList = new LinkedList<>(Arrays.asList(JacksonUtil.readValue(readLogs, ReadLog[].class)));
        return readLogFacade.addReadLog(userId, readLogList, clientInfo);
    }

    @Override
    public long getLastReadTime(long bookId, long userId) throws ReadTimeServiceException {
        return getLastReadTime(bookId, Collections.singleton(userId)).get(userId);
    }

    @Override
    public Map<Long, Long> getLastReadTime(long bookId, Collection<Long> userIds) throws ReadTimeServiceException {
        return readLogFacade.getLastReadTime(bookId, userIds);
    }
}
