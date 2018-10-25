package com.netease.snailreader.service.readtime.api;

import java.util.Collection;
import java.util.Map;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.ReadLogResult;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

/**
 * @author baizhichao
 */
@DubboService(mock = "true")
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

    /**
     * 添加阅读日志
     *
     * @param userId   用户id
     * @param readLogs 阅读日志的json数组字符串
     * @param extraMap 额外的参数传递
     */
    ReadLogResult addReadLogV3(long userId, String readLogs,
                               Map<String, Object> extraMap) throws ReadTimeServiceException;

    /**
     * 获取用户阅读某本书的最近时间(如果没有阅读过，返回0)
     * 先后查询ReadLog和ReadProgress
     *
     * @param bookId 书籍id
     * @param userId 用户id
     */
    long getLastReadTime(long bookId, long userId) throws ReadTimeServiceException;

    /**
     * 获取用户阅读某本书的最近时间(如果没有阅读过，返回0)
     * 先后查询ReadLog和ReadProgress
     *
     * @param bookId  书籍id
     * @param userIds 用户id
     */
    Map<Long, Long> getLastReadTime(long bookId, Collection<Long> userIds) throws ReadTimeServiceException;
}
