package com.netease.snailreader.service.readtime.api;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

@DubboService
public interface WebReadTimeService {

    /**
     * 获取用户WEB今日已读字数
     *
     * @param userId  获取时长的用户id
     * @param nowTime 当前时间
     * @return 返回用户今日已读字数（个）
     */
    int getDayReadWords(long userId, long nowTime) throws ReadTimeServiceException;

    /**
     * 获取用户WEB今日已读时长
     *
     * @param userId  获取时长的用户id
     * @param nowTime 当前时间
     * @return 返回用户今日已读（秒）
     */
    int getDayReadTimes(long userId, long nowTime) throws ReadTimeServiceException;

    /**
     * 获取用户WEB所有产生的阅读时长（非有效阅读时长）
     *
     * @param userId 用户id
     * @return 用户的阅读时长（秒）
     */
    int getTotalReadTimes(long userId) throws ReadTimeServiceException;
    
    /**
     * 获取用户某天阅读书籍时长
     * @param userId  用户id
     * @param bookId  书籍id
     * @param dayTime 日期，yyyyMMdd格式
     * @return        阅读秒数
     */
    int getDayBookReadTimes(long userId, long bookId, int dayTime);
}