package com.netease.snailreader.service.readtime.api;

import java.util.Collection;
import java.util.Map;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

@DubboService
public interface ReadTimeService {

    /**
     * 添加APP计时类型时长
     *
     * @param userId    用户id
     * @param gainTimes 获取时长时间，单位秒
     * @param gainWay   获取时长方式
     * @param nowTime   当前时间
     * @param relatedId 获取时长关联id
     * @param platform  时长使用平台
     * @param deviceId  获取时长的设备id
     * @param startTime 时长有效期-起始时间
     * @param endTime   时长有效期-截止时间
     */
    void addCountDownReadTime(long userId, int gainTimes, int gainWay, long nowTime, String relatedId, String platform,
                              String deviceId, long startTime, long endTime) throws ReadTimeServiceException;

    /**
     * 添加APP截止类型时长
     *
     * @param userId    用户id
     * @param days      获取时长时间，单位天
     * @param gainWay   获取时长方式
     * @param nowTime   当前时间
     * @param relatedId 获取时长关联id
     * @param platform  时长使用平台
     * @param deviceId  获取时长的设备id
     */
    void addDeadLineReadTime(long userId, int days, int gainWay, long nowTime, String relatedId, String platform,
                             String deviceId) throws ReadTimeServiceException;

    /**
     * 赠送APP截止类型时长
     *
     * @param userIds  用户id集合
     * @param days     获取时长时间，单位天
     * @param operator 操作者信息
     * @param remark   赠送备注
     */
    void grantDeadLineReadTime(Collection<Long> userIds, int days, String operator,
                               String remark) throws ReadTimeServiceException;

    /**
     * 获取APP计时类型时长
     *
     * @param userId  获取时长的用户id
     * @param nowTime 获取时长的当前时间
     * @return 返回当前用户对应nowTime所在当天的所有计时类型时长，单位秒
     */
    int getCountDownReadTime(long userId, long nowTime) throws ReadTimeServiceException;

    /**
     * 获取用户APP截止型时长的截止日期
     *
     * @param userId 获取时长的用户id
     * @return 返回当前用户截止型时长的截止时间戳，如果没有记录则返回0
     */
    long getDeadLineReadTime(long userId) throws ReadTimeServiceException;

    /**
     * 获取用户APP截止型时长的截止日期
     *
     * @param userIds 获取时长的用户id
     * @return 返回 Map(userId -> deadLineEndTime) ,其中 deadLineEndTime 是用户截止型时长的截止时间戳，如果没有记录则返回0
     */
    Map<Long, Long> getDeadLineReadTime(Collection<Long> userIds) throws ReadTimeServiceException;

    /**
     * 获取用户APP今日剩余可用阅读时长
     *
     * @param userId  获取时长的用户id
     * @param nowTime 当前时间
     * @return 返回用户今日剩余可用阅读时长（秒）
     */
    int getLeftDayReadTimes(long userId, long nowTime) throws ReadTimeServiceException;

    /**
     * 获取用户APP今日已读字数
     *
     * @param userId  获取时长的用户id
     * @param nowTime 当前时间
     * @return 返回用户今日已读字数（个）
     */
    int getDayReadWords(long userId, long nowTime) throws ReadTimeServiceException;

    /**
     * 获取用户APP所有产生的阅读时长（非有效阅读时长）
     *
     * @param userId 用户id
     * @return 用户的阅读时长（秒）
     */
    int getTotalReadTimes(long userId) throws ReadTimeServiceException;
}