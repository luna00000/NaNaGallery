package com.netease.snailreader.service.readtime.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.ActivityReadTimeService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.facade.ReadTimeFacade;
import com.netease.snailreader.service.readtime.impl.business.service.activity.GiftCodeService;
import com.netease.snailreader.service.readtime.impl.business.service.activity.UserActivityRecordService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeGainWay;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserActivityRecord;
import com.netease.snailreader.service.readtime.impl.util.JacksonUtil;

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

    @Override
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
                readTimeFacade.addDeadLineReadTime(inviteeId, giftDays, gainWay, nowTime, String.valueOf(record.getId()),
                                                   ClientPlatform.CLIENT.getStringValue(), deviceId);
                readTimeFacade.addDeadLineReadTime(inviterId, giftDays, gainWay, nowTime, String.valueOf(record.getId()),
                                                   ClientPlatform.CLIENT.getStringValue(), null);
                return record.getId();
            }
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

                UserActivityRecord record = new UserActivityRecord();
                record.setActivityCode(activityCode);
                record.setUserId(userId);
                record.setRelatedId(activityCode);
                record.setDeviceId(deviceId);
                Map<String, Object> extraInfo = new HashMap<>();
                extraInfo.put("giftCode", giftCode);
                extraInfo.put("giftDays", giftDays);
                record.setExtraInfo(JacksonUtil.toString(extraInfo));
                record.setStatus(2); // FINISHED
                record.setCreateTime(nowTime);
                record.setUpdateTime(nowTime);
                userActivityRecordService.add(record);

                int gainWay = ReadTimeGainWay.ACTIVITY_GIFT_GIFT_CODE.getIntValue();
                readTimeFacade.addDeadLineReadTime(userId, giftDays, gainWay, nowTime, String.valueOf(record.getId()),
                                                   ClientPlatform.CLIENT.getStringValue(), deviceId);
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
