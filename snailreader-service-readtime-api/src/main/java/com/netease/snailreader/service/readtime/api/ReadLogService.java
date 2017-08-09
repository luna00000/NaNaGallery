package com.netease.snailreader.service.readtime.api;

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
}
