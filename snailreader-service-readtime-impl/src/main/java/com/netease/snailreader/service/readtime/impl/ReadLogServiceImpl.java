package com.netease.snailreader.service.readtime.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.util.CollectionUtil;
import com.netease.snailreader.service.readtime.api.ReadLogService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.facade.ReadLogFacade;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.util.JacksonUtil;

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
        if (extraMap == null) {
            extraMap = new HashMap<>();
        }

        ClientInfo clientInfo = null;
        Object obj = extraMap.get("clientInfo");
        if (obj != null) {
            clientInfo = JacksonUtil.convertValue(obj, ClientInfo.class);
        }

        List<ReadLog> readLogList = CollectionUtil.createList(JacksonUtil.readValue(readLogs, ReadLog[].class));
        readLogFacade.addReadLog(userId, readLogList, clientInfo);
    }
}
