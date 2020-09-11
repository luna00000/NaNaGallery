package com.netease.snailreader.service.readtime.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import org.apache.dubbo.config.annotation.Service;
import org.joda.time.DateTime;
import org.joda.time.DateTimeConstants;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.ActivityReadTimeService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.facade.ReadTimeFacade;
import com.netease.snailreader.service.readtime.impl.business.service.ExpireReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserCoinService;
import com.netease.snailreader.service.readtime.impl.business.service.UserAccountService;
import com.netease.snailreader.service.readtime.impl.business.service.activity.GiftCodeService;
import com.netease.snailreader.service.readtime.impl.business.service.activity.UserActivityRecordService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeGainWay;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinGainWay;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinType;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserGiftCodeMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserActivityRecord;

/**
 * Created On 08/08 2017
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
public class ActivityReadTimeServiceImpl implements ActivityReadTimeService {

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private UserActivityRecordService userActivityRecordService;

    @Autowired
    private GiftCodeService giftCodeService;

    @Autowired
    private ReadTimeFacade readTimeFacade;

    @Autowired
    private LocalReadTimeService localReadTimeService;

    @Autowired
    private LocalUserCoinService localUserCoinService;

    @Autowired
    private UserAccountService userAccountService;

    @Autowired
    private ExpireReadTimeService expireReadTimeService;

    @Autowired
    private UserGiftCodeMapper userGiftCodeMapper;

    @Override
    @Deprecated
    public long addInviteCodeReadTime(final String activityCode, final long inviteeId, final String deviceId,
                                      final long inviterId, final String inviteCode, final int giftDays,
                                      final long nowTime) throws ReadTimeServiceException {
        return transactionSupport.doWithTransaction(new Callable<Long>() {
            @Override
            public Long call() {
                UserActivityRecord record = new UserActivityRecord();
                record.setActivityCode(activityCode);
                record.setUserId(inviteeId);
                record.setRelatedId(String.valueOf(inviterId));
                record.setDeviceId(deviceId);
                Map<String, Object> extraInfo = new HashMap<>();
                extraInfo.put("inviteCode", inviteCode);
                extraInfo.put("giftDays", giftDays);
                record.setExtraInfo(JacksonUtil.toString(extraInfo));
                record.setStatus(2); // FINISHED
                record.setCreateTime(nowTime);
                record.setUpdateTime(nowTime);
                userActivityRecordService.add(record);

                int gainWay = ReadTimeGainWay.ACTIVITY_GIFT_INVITE_CODE.getIntValue();
                readTimeFacade
                        .addDeadLineReadTime(inviteeId, giftDays, gainWay, nowTime, String.valueOf(record.getId()),
                                             ClientPlatform.CLIENT.getStringValue(), deviceId);
                readTimeFacade
                        .addDeadLineReadTime(inviterId, giftDays, gainWay, nowTime, String.valueOf(record.getId()),
                                             ClientPlatform.CLIENT.getStringValue(), null);
                return record.getId();
            }
        });
    }

    @Override
    public long addInviteCodeReadTimeWithBonus(final String activityCode, final long inviteeId, final String deviceId,
                                               final long inviterId, final String inviteCode, final int inviteeDays,
                                               final int inviterDays,
                                               final long nowTime) throws ReadTimeServiceException {
        return transactionSupport.doWithTransaction(new Callable<Long>() {
            @Override
            public Long call() {
                UserActivityRecord record = new UserActivityRecord();
                record.setActivityCode(activityCode);
                record.setUserId(inviteeId);
                record.setRelatedId(String.valueOf(inviterId));
                record.setDeviceId(deviceId);
                Map<String, Object> extraInfo = new HashMap<>();
                extraInfo.put("inviteCode", inviteCode);
                extraInfo.put("giftDays", inviteeDays);      // 为了兼容性保留此字段
                extraInfo.put("inviteeDays", inviteeDays);
                extraInfo.put("inviterDays", inviterDays);
                record.setExtraInfo(JacksonUtil.toString(extraInfo));
                record.setStatus(2);                         // FINISHED
                record.setCreateTime(nowTime);
                record.setUpdateTime(nowTime);
                userActivityRecordService.add(record);

                int gainWay = ReadTimeGainWay.ACTIVITY_GIFT_INVITE_CODE.getIntValue();
                readTimeFacade
                        .addDeadLineReadTime(inviteeId, inviteeDays, gainWay, nowTime, String.valueOf(record.getId()),
                                             ClientPlatform.CLIENT.getStringValue(), deviceId);
                readTimeFacade
                        .addDeadLineReadTime(inviterId, inviterDays, gainWay, nowTime, String.valueOf(record.getId()),
                                             ClientPlatform.CLIENT.getStringValue(), null);
                return record.getId();
            }
        });
    }

    @Override
    public long addActivityAwardReadTime(final String activityCode, final String relatedId, final long userId,
                                         final String deviceId, final int giftDays, final String extraInfo,
                                         final int status, final long nowTime, final int gainWay,
                                         final String platform) throws ReadTimeServiceException {
        return transactionSupport.doWithTransaction(new Callable<Long>() {
            @Override
            public Long call() throws Exception {
                UserActivityRecord record = new UserActivityRecord();
                record.setActivityCode(activityCode);
                record.setRelatedId(relatedId);
                record.setUserId(userId);
                record.setDeviceId(deviceId);
                record.setStatus(status);
                record.setCreateTime(nowTime);
                record.setUpdateTime(nowTime);
                record.setExtraInfo(extraInfo);
                userActivityRecordService.add(record);

                long awardUserId = retrieveAwardUserId(userId, deviceId, nowTime);
                String relatedId = String.valueOf(record.getId());
                readTimeFacade
                        .addDeadLineReadTime(awardUserId, giftDays, gainWay, nowTime, relatedId, platform, deviceId);
                return record.getId();
            }
        });
    }

    @Override
    public Map<Long, Long> addActivityAwardReadTime(String activityCode, String relatedId,
                                                    Map<Long, Integer> userGiftDays, String extraInfo, int status,
                                                    long time, int gainWay,
                                                    String platform) throws ReadTimeServiceException {
        return transactionSupport.doWithTransaction(() -> {
            Map<Long, Long> result = new HashMap<>(userGiftDays.size());
            for (Map.Entry<Long, Integer> entry : userGiftDays.entrySet()) {
                long userId = entry.getKey();
                int giftDays = entry.getValue();
                long id = addActivityAwardReadTime(activityCode, relatedId, userId, null, giftDays, extraInfo, status,
                                                   time, gainWay, platform);
                result.put(userId, id);
            }
            return result;
        });
    }

    @Override
    public long addGiftCodeReadTime(final String activityCode, final long userId, final String deviceId,
                                    final String giftCode, final int giftDays,
                                    final long nowTime) throws ReadTimeServiceException {
        return transactionSupport.doWithTransaction(new Callable<Long>() {
            @Override
            public Long call() throws Exception {
                giftCodeService.updateUsedCount(giftCode, 1);
                userGiftCodeMapper.updateStatus(giftCode, -1);   // "-1" means used

                UserActivityRecord record = new UserActivityRecord();
                record.setActivityCode(activityCode);
                record.setUserId(userId);
                record.setRelatedId(giftCode);
                record.setDeviceId(deviceId);
                Map<String, Object> extraInfo = new HashMap<>();
                extraInfo.put("giftCode", giftCode);
                extraInfo.put("giftDays", giftDays);
                record.setExtraInfo(JacksonUtil.toString(extraInfo));
                record.setStatus(2); // FINISHED
                record.setCreateTime(nowTime);
                record.setUpdateTime(nowTime);
                userActivityRecordService.add(record);

                long awardUserId = retrieveAwardUserId(userId, deviceId, nowTime);
                int gainWay = ReadTimeGainWay.ACTIVITY_GIFT_GIFT_CODE.getIntValue();
                String relatedId = String.valueOf(record.getId());
                readTimeFacade.addDeadLineReadTime(awardUserId, giftDays, gainWay, nowTime, relatedId,
                                                   ClientPlatform.CLIENT.getStringValue(), deviceId);
                return record.getId();
            }
        });
    }

    /**
     * 比较当前账号跟设备账号的阅读时长，哪个长加在哪个上
     */
    private long retrieveAwardUserId(long userId, String deviceId, long nowTime) {
        long deviceUserId = userAccountService.getDeviceUserId(deviceId);
        if (deviceUserId > 0 && userId != deviceUserId) {
            List<Long> userIds = new ArrayList<>(2);
            userIds.add(userId);
            userIds.add(deviceUserId);
            Map<Long, Long> expireTimes = expireReadTimeService.getExpireTimes(userIds);
            long deviceExpireTimes = expireTimes.get(deviceUserId);
            if (expireTimes.get(userId) < deviceExpireTimes && deviceExpireTimes > nowTime) {
                return deviceUserId;
            }
        }
        return userId;
    }

    @Override
    public long addDayReadTimeGift(final String activityCode, final long userId, final String deviceId,
                                   final String relatedId, final String extraInfo, final int status,
                                   final int giftReadTimes) throws ReadTimeServiceException {

        final DateTime now = DateTime.now();
        return transactionSupport.doWithTransaction(new Callable<Long>() {
            @Override
            public Long call() {
                long time = now.getMillis();
                UserActivityRecord record = new UserActivityRecord();
                record.setActivityCode(activityCode);
                record.setUserId(userId);
                record.setRelatedId(relatedId);
                record.setDeviceId(deviceId);
                record.setExtraInfo(extraInfo);
                record.setStatus(status);
                record.setCreateTime(time);
                record.setUpdateTime(time);
                userActivityRecordService.add(record);

                String platform = ClientPlatform.CLIENT.getStringValue();
                ReadTimeGainWay gainWay = ReadTimeGainWay.ACTIVITY_COUNTDOWN;
                long startTime = now.withMillisOfDay(0).getMillis();
                long endTime = startTime + DateTimeConstants.MILLIS_PER_DAY;

                ReadTime readTime = ReadTime
                        .newInstance(userId, platform, deviceId, time, gainWay.getIntValue(), gainWay.getType(),
                                     String.valueOf(record.getId()), giftReadTimes, startTime, endTime);
                localReadTimeService.addReadTime(readTime);
                return record.getId();
            }
        });
    }

    @Override
    public long addUserCoinGift(final String activityCode, final long userId, final String deviceId,
                                final String relatedId, final String extraInfo, final int status, final int gainCoins,
                                final String platform) throws ReadTimeServiceException {
        final DateTime now = DateTime.now();
        return transactionSupport.doWithTransaction(new Callable<Long>() {
            @Override
            public Long call() {
                long time = now.getMillis();
                UserActivityRecord record = new UserActivityRecord();
                record.setActivityCode(activityCode);
                record.setUserId(userId);
                record.setRelatedId(relatedId);
                record.setDeviceId(deviceId);
                record.setExtraInfo(extraInfo);
                record.setStatus(status);
                record.setCreateTime(time);
                record.setUpdateTime(time);
                userActivityRecordService.add(record);

                int gainWay = UserCoinGainWay.ACTIVITY_GIFT.getIntValue();
                int coinType = UserCoinType.FREELY.getIntValue();
                localUserCoinService
                        .addUserCoins(userId, platform, coinType, gainCoins, gainWay, String.valueOf(record.getId()),
                                      deviceId);
                return record.getId();
            }
        });
    }

    @Override
    public void addChannelGiftReadTime(final String activityCode, final long userId, final String platform,
                                       final String channelId, final String clientVersion, final String deviceId,
                                       final int days, final long nowTime) throws ReadTimeServiceException {
        transactionSupport.doWithTransaction(new Runnable() {
            @Override
            public void run() {
                UserActivityRecord record = new UserActivityRecord();
                record.setActivityCode(activityCode);
                record.setUserId(userId);
                record.setRelatedId(activityCode);
                record.setDeviceId(deviceId);
                Map<String, Object> extraInfo = new HashMap<>();
                extraInfo.put("platform", platform);
                extraInfo.put("channelId", channelId);
                extraInfo.put("clientVersion", clientVersion);
                record.setExtraInfo(JacksonUtil.toString(extraInfo));
                record.setStatus(2);
                record.setCreateTime(nowTime);
                record.setUpdateTime(nowTime);

                userActivityRecordService.add(record);

                String relatedId = String.valueOf(record.getId());
                int gainWay = ReadTimeGainWay.ACTIVITY_DEADLINE.getIntValue();
                readTimeFacade.addDeadLineReadTime(userId, days, gainWay, nowTime, relatedId, platform, deviceId);
            }
        });
    }
}
