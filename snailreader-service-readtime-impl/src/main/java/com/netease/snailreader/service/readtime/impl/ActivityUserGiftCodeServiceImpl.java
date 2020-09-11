package com.netease.snailreader.service.readtime.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;

import org.apache.dubbo.config.annotation.Service;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.ActivityUserGiftCodeService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.facade.UserGiftCodeFacade;
import com.netease.snailreader.service.readtime.impl.business.service.activity.UserActivityRecordService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserActivityRecord;

@Service
public class ActivityUserGiftCodeServiceImpl implements ActivityUserGiftCodeService {

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private UserActivityRecordService userActivityRecordService;

    @Autowired
    private UserGiftCodeFacade userGiftCodeFacade;

    @Override
    public long addInviteCodeReadTimeWithBonus(final String activityCode, final long inviteeId, final String deviceId,
                                               final long inviterId, final String inviteCode, final int inviteeDays,
                                               final int inviterDays, final String inviteeActivityCode,
                                               final String inviterActivityCode, final long nowTime,
                                               final int type) throws ReadTimeServiceException {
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

                DateTime startDate = DateTime.now().withMillisOfDay(0);
                DateTime endDate = startDate.plusDays(7);

                userGiftCodeFacade.addUserGiftCode(inviteeId, inviteeActivityCode, type, startDate.getMillis(),
                                                   endDate.getMillis(), String.valueOf(record.getId()));
                userGiftCodeFacade.addUserGiftCode(inviterId, inviterActivityCode, type, startDate.getMillis(),
                                                   endDate.getMillis(), String.valueOf(record.getId()));
                
                return record.getId();
            }
        });
    }
}
