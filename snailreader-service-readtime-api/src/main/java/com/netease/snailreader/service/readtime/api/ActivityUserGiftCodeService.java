package com.netease.snailreader.service.readtime.api;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

@DubboService
public interface ActivityUserGiftCodeService {

    /**
     * <b>此接口不做任何校验，调用方必须保证传入参数全部有效，且满足参与活动条件</b>
     * 添加邀请码活动奖励礼品卡，同时添加活动参与记录
     * <p>
     * 1.添加UserActivityRecord，其中:
     * userId = inviteeId
     * relatedId = inviterId
     * extraInfo = {"inviteCode": inviteCode, "giftDays": inviteeDays,
     * "inviteeDays": inviteeDays, "inviterDays": inviterDays}
     * 2.为inviteeId和inviterId分别添加礼品卡，其中:
     * activityCode = inviteeActivityCode
     * activityCode = inviterActivityCode
     * relatedId = UserActivityRecord.id
     *
     * @param activityCode        活动代号
     * @param inviteeId           被邀请人用户id
     * @param deviceId            被邀请人设备id
     * @param inviterId           邀请人用户id
     * @param inviteCode          邀请码
     * @param inviteeDays         被邀请者获得的奖励天数
     * @param inviterDays         邀请者获得的奖励天数
     * @param inviteeActivityCode 被邀请者获得礼品卡对应活动代码
     * @param inviterActivityCode 邀请者获得礼品卡对应活动代码
     * @param nowTime             活动参与时间
     * @param type                礼品卡类型
     * @return 活动参与记录(UserActivityRecord)的id
     */
    long addInviteCodeReadTimeWithBonus(String activityCode, long inviteeId, String deviceId, long inviterId,
                                        String inviteCode, int inviteeDays, int inviterDays, String inviteeActivityCode,
                                        String inviterActivityCode, long nowTime,
                                        int type) throws ReadTimeServiceException;
}
