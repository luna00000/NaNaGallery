package com.netease.snailreader.service.readtime.api;

import java.util.Collection;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

@DubboService
public interface UserGiftCodeService {

    /**
     * 添加礼品卡
     *
     * @param userId        用户id
     * @param activityCode  活动code
     * @param type          礼品卡类型
     * @param effectiveTime 礼品卡生效时间
     * @param expireTime    礼品卡过期时间
     * @return 添加的礼品卡id
     * @Param relatedId     关联id
     */
    long addUserGiftCode(long userId, String activityCode, int type, long effectiveTime, long expireTime,
                         String relatedId) throws ReadTimeServiceException;

    /**
     * 后台赠送礼品卡接口
     *
     * @param userIds       用户id
     * @param activityCode  活动code
     * @param type          礼品卡类型
     * @param effectiveTime 礼品卡生效时间
     * @param expireTime    礼品卡过期时间
     * @param operator      操作人
     * @param remark        赠送理由
     */
    void grantUserGiftCode(Collection<Long> userIds, String activityCode, int type, long effectiveTime, long expireTime,
                           String operator, String remark) throws ReadTimeServiceException;
}
