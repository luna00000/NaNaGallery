package com.netease.snailreader.service.readtime.api;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

/**
 * Created On 08/08 2017
 * 活动赠送时长的接口
 *
 * @author hzpengjunjian@corp.netease.com
 */
@DubboService
public interface ActivityReadTimeService {

    /**
     * <b>此接口不做任何校验，调用方必须保证传入参数全部有效，且满足参与活动条件</b>
     * 添加邀请码活动奖励时长，同时添加活动参与记录
     * <p>
     * 1.添加UserActivityRecord，其中:
     * userId = inviteeId
     * relatedId = inviterId
     * extraInfo = {"inviteCode": inviteCode, "giftDays": giftDays}
     * 2.为inviteeId和inviterId分别添加ReadTime，其中:
     * gainWay = 40
     * relatedId = UserActivityRecord.id
     * platform = "_client"
     *
     * @param activityCode 活动代号
     * @param inviteeId    被邀请人用户id
     * @param deviceId     被邀请人设备id
     * @param inviterId    邀请人用户id
     * @param inviteCode   邀请码
     * @param giftDays     奖励天数
     * @param nowTime      活动参与时间
     * @return 活动参与记录(UserActivityRecord)的id
     */
    long addInviteCodeReadTime(String activityCode, long inviteeId, String deviceId, long inviterId, String inviteCode,
                               int giftDays, long nowTime) throws ReadTimeServiceException;

    /**
     * <b>此接口不做任何校验，调用方必须保证传入参数全部有效，且满足参与活动条件</b>
     * 添加兑换码活动奖励时长，同时添加活动参与记录
     * <p>
     * 1.邀请码使用次数+1
     * 2.添加UserActivityRecord，其中:
     * relatedId = activityCode
     * extraInfo = {"giftCode": giftCode, "giftDays": giftDays}
     * 2.为userId添加ReadTime，其中:
     * gainWay = 41
     * relatedId = UserActivityRecord.id
     * platform = "_client"
     *
     * @param activityCode 活动代号
     * @param userId       用户id
     * @param deviceId     设备id
     * @param giftCode     邀请码
     * @param giftDays     奖励天数
     * @param nowTime      活动参与时间
     * @return 活动参与记录(UserActivityRecord)的id
     */
    long addGiftCodeReadTime(String activityCode, long userId, String deviceId, String giftCode, int giftDays,
                             long nowTime) throws ReadTimeServiceException;

    /**
     * 添加客户端渠道礼包时长
     *
     * @param activityCode  活动代码
     * @param userId        用户id
     * @param platform      客户端平台
     * @param channelId     客户端渠道
     * @param clientVersion 客户端版本
     * @param deviceId      设备id
     * @param days          赠送时长（天）
     * @param nowTime       当前时间
     */
    void addChannelGiftReadTime(String activityCode, long userId, String platform, String channelId,
                                String clientVersion, String deviceId, int days,
                                long nowTime) throws ReadTimeServiceException;
}
