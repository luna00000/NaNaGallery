package com.netease.snailreader.service.readtime.api;

import java.util.Map;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

/**
 * @author baizhichao
 */
@DubboService
public interface ReadLogService {

    /**
     * 添加阅读日志
     *
     * @param userId   用户id
     * @param readLogs 阅读日志的json数组字符串
     */
    void addReadLog(long userId, String readLogs) throws ReadTimeServiceException;

    /**
     * 添加阅读日志
     *
     * @param userId   用户id
     * @param readLogs 阅读日志的json数组字符串
     * @param extraMap 额外的参数传递
     */
    void addReadLogV2(long userId, String readLogs, Map<String, Object> extraMap) throws ReadTimeServiceException;
}
