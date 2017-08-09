package com.netease.snailreader.service.readtime.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.ActivityReadTimeService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.facade.ReadTimeFacade;

/**
 * Created On 08/08 2017
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
public class ActivityReadTimeServiceImpl implements ActivityReadTimeService {

    @Autowired
    private ReadTimeFacade readTimeFacade;

    @Override
    public long addInviteCodeReadTime(String activityCode, long inviteeId, String deviceId, long inviterId,
                                      String inviteCode, int giftDays, long nowTime) throws ReadTimeServiceException {
        return readTimeFacade
                .addInviteCodeReadTime(activityCode, inviteeId, deviceId, inviterId, inviteCode, giftDays, nowTime);
    }

    @Override
    public long addGiftCodeReadTime(String activityCode, long userId, String deviceId, String giftCode, int giftDays,
                                    long nowTime) throws ReadTimeServiceException {
        return readTimeFacade.addGiftCodeReadTime(activityCode, userId, deviceId, giftCode, giftDays, nowTime);
    }
}
