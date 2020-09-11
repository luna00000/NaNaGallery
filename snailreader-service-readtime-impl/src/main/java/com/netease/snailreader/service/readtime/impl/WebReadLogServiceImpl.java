package com.netease.snailreader.service.readtime.impl;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.apache.dubbo.config.annotation.Service;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.WebReadLogService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.facade.WebReadLogFacade;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;

/**
 * @author baizhichao
 */
@Service
public class WebReadLogServiceImpl implements WebReadLogService {

    @Autowired
    private WebReadLogFacade readLogFacade;

    @Override
    public void addReadLog(long userId, String readLogs, Map<String, Object> extraMap) throws ReadTimeServiceException {
        List<ReadLog> readLogList = new LinkedList<>(Arrays.asList(JacksonUtil.readValue(readLogs, ReadLog[].class)));
        readLogFacade.addReadLog(userId, readLogList);
    }
}
