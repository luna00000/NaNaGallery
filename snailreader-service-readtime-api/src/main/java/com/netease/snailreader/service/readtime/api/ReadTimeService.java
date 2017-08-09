package com.netease.snailreader.service.readtime.api;

import java.util.List;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

@DubboService
public interface ReadTimeService {

    /**
     * 获取所有的时长商品，客户端需根据场景过滤
     *
     * @return 时长商品列表
     */
    List<ReadTimeGood> getGoods() throws ReadTimeServiceException;

    /**
     * 获取指定商品id的商品信息
     *
     * @param goodId 商品id
     * @return 商品信息
     */
    ReadTimeGood getGood(long goodId) throws ReadTimeServiceException;

    /**
     * 添加计时类型时长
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
     * 添加截止类型时长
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
     * 获取计时类型时长
     *
     * @param userId  获取时长的用户id
     * @param nowTime 获取时长的当前时间
     * @param app     是否为客户端时长，传null表示所有
     * @return 返回当前用户对应nowTime所在当天的所有计时类型时长，单位秒
     */
    int getCountDownReadTime(long userId, long nowTime, Boolean app) throws ReadTimeServiceException;

    /**
     * 获取用户截止型时长的截止日期
     *
     * @param userId 获取时长的用户id
     * @param app    是否为客户端时长，传null表示所有
     * @return 返回当前用户截止型时长的截止时间戳，如果没有记录则返回0
     */
    long getDeadLineReadTime(long userId, Boolean app) throws ReadTimeServiceException;

    /**
     * 获取用户今日剩余可用阅读时长
     *
     * @param userId  获取时长的用户id
     * @param nowTime 当前时间
     * @return 返回用户今日剩余可用阅读时长（秒）
     */
    int getLeftDayReadTimes(long userId, long nowTime) throws ReadTimeServiceException;

    /**
     * 获取用户今日剩余可用阅读时长
     *
     * @param userId  获取时长的用户id
     * @param nowTime 当前时间
     * @return 返回用户今日剩余可用阅读时长（秒）
     */
    int getDayReadWords(long userId, long nowTime) throws ReadTimeServiceException;
}