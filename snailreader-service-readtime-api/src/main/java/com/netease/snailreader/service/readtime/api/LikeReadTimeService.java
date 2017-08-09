package com.netease.snailreader.service.readtime.api;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

/**
 * @author baizhichao
 */
@DubboService
public interface LikeReadTimeService {

    /**
     * 点赞扣时长逻辑
     *
     * @param fromUserId   点赞用户id，扣时长
     * @param toUserId     被点赞用户id，加时长
     * @param likeRecordId 点赞记录id
     * @return 消耗时长（秒）
     */
    int consumeReadTime(long fromUserId, long toUserId, long likeRecordId) throws ReadTimeServiceException;
}
