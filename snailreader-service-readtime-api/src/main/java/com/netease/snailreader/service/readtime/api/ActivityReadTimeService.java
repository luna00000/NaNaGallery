package com.netease.snailreader.service.readtime.api;

import java.util.Map;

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
     * <p>
     * 2018.08 更新了邀请逻辑, 请使用{@link #addInviteCodeReadTimeWithBonus}, 该方法更灵活
     */
    @Deprecated
    long addInviteCodeReadTime(String activityCode, long inviteeId, String deviceId, long inviterId, String inviteCode,
                               int giftDays, long nowTime) throws ReadTimeServiceException;

    /**
     * <b>此接口不做任何校验，调用方必须保证传入参数全部有效，且满足参与活动条件</b>
     * 添加邀请码活动奖励时长，同时添加活动参与记录
     * <p>
     * 1.添加UserActivityRecord，其中:
     * userId = inviteeId
     * relatedId = inviterId
     * extraInfo = {"inviteCode": inviteCode, "giftDays": giftDays,
     * "inviteeDays": inviteeDays, "inviterDays": inviterDays}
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
     * @param inviteeDays  被邀请者获得的奖励天数
     * @param inviterDays  邀请者获得的奖励天数
     * @param nowTime      活动参与时间
     * @return 活动参与记录(UserActivityRecord)的id
     */
    long addInviteCodeReadTimeWithBonus(String activityCode, long inviteeId, String deviceId, long inviterId,
                                        String inviteCode, int inviteeDays, int inviterDays,
                                        long nowTime) throws ReadTimeServiceException;

    /**
     * <b>此接口不做任何校验，调用方必须保证传入参数全部有效，且满足参与活动条件</b>
     * 添加活动的奖励时长，同时添加活动参与记录，这个方法开放参数很多，适用于大多说情况
     * <p>
     * <b>会比较当前账号跟设备账号的时长，将时长持久化在长的账号上</b>
     *
     * @param activityCode 活动代号
     * @param relatedId    活动记录参数
     * @param userId       用户id
     * @param deviceId     设备id
     * @param giftDays     奖励天数
     * @param extraInfo    补充信息
     * @param status       状态
     * @param nowTime      活动参与时间
     * @param gainWay      获取方式
     * @param platform     平台
     * @return 活动参与记录(UserActivityRecord)的id
     */
    long addActivityAwardReadTime(String activityCode, String relatedId, long userId, String deviceId, int giftDays,
                                  String extraInfo, int status, long nowTime, int gainWay,
                                  String platform) throws ReadTimeServiceException;

    /**
     * <b>此接口不做任何校验，调用方必须保证传入参数全部有效，且满足参与活动条件</b>
     * 同时为多个用户添加活动的奖励时长，同时添加活动参与记录
     * <p>
     *
     * @param activityCode 活动代号
     * @param relatedId    活动记录参数, 多个用户相同
     * @param extraInfo    补充信息，多个用户会相同
     * @param userGiftDays userId - giftDays map
     * @param status       状态
     * @param time         活动参与时间
     * @param gainWay      获取方式
     * @param platform     平台
     * @return 活动参与记录(UserActivityRecord)的id
     */
    Map<Long, Long> addActivityAwardReadTime(String activityCode, String relatedId, Map<Long, Integer> userGiftDays,
                                             String extraInfo, int status, long time, int gainWay,
                                             String platform) throws ReadTimeServiceException;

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
     * <b>会比较当前账号跟设备账号的时长，将时长持久化在长的账号上</b>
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
     * 为用户发放当天阅读时长，并添加活动参与记录
     *
     * @param activityCode  活动代号
     * @param userId        用户id
     * @param deviceId      设备id
     * @param relatedId     活动记录参数
     * @param extraInfo     活动记录参数
     * @param status        活动记录参数
     * @param giftReadTimes 赠送的当日阅读时长(秒)
     * @return 活动参与记录(UserActivityRecord)的id
     */
    long addDayReadTimeGift(String activityCode, long userId, String deviceId, String relatedId, String extraInfo,
                            int status, int giftReadTimes) throws ReadTimeServiceException;

    /**
     * 为用户发放蜗牛壳，并添加活动参与记录
     *
     * @param activityCode 活动代号
     * @param userId       用户id
     * @param deviceId     设备id
     * @param relatedId    活动记录参数
     * @param extraInfo    活动记录参数
     * @param status       活动记录参数
     * @param gainCoins    赠送的蜗牛壳数
     * @param platform     客户端平台(蜗牛壳会加到这个平台)
     * @return 活动参与记录(UserActivityRecord)的id
     */
    long addUserCoinGift(String activityCode, long userId, String deviceId, String relatedId, String extraInfo,
                         int status, int gainCoins, String platform) throws ReadTimeServiceException;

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
