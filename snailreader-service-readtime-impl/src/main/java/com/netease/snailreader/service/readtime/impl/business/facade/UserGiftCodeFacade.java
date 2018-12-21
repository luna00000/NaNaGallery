package com.netease.snailreader.service.readtime.impl.business.facade;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserGiftCodeService;
import com.netease.snailreader.service.readtime.impl.business.service.activity.GiftCodeService;
import com.netease.snailreader.service.readtime.impl.business.service.activity.UserActivityRecordService;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserActivityRecord;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserGiftCode;

@Service
public class UserGiftCodeFacade {
    @Autowired
    private GiftCodeService giftCodeService;

    @Autowired
    private UserActivityRecordService userActivityRecordService;

    @Autowired
    private LocalUserGiftCodeService localUserGiftCodeService;

    @Transactional(rollbackFor = Exception.class)
    public long addUserGiftCode(long userId, String activityCode, int type, long effectiveTime, long expireTime,
                                String relatedId) {
        String giftCode = giftCodeService.newGiftCode(activityCode);
        if (StringUtils.isBlank(giftCode)) {
            throw new ReadTimeServiceException("giftCode exhausted!");
        }
        UserGiftCode userGiftCode = new UserGiftCode();
        userGiftCode.setUserId(userId);
        userGiftCode.setActivityCode(activityCode);
        userGiftCode.setGiftCode(giftCode);
        userGiftCode.setEffectiveTime(effectiveTime);
        userGiftCode.setExpireTime(expireTime);
        userGiftCode.setType(type);
        userGiftCode.setStatus(0);
        userGiftCode.setRelatedId(relatedId);
        localUserGiftCodeService.add(userGiftCode);
        return userGiftCode.getId();
    }

    @Transactional
    public long addActivityUserGiftCode(long userId, String giftCodeActivityCode, int type, long effectiveTime,
                                        long expireTime, String giftCodeRelatedId, String activityCode, int status,
                                        String relatedId, String deviceId,
                                        String extraInfo) throws ReadTimeServiceException {
        String giftCode = giftCodeService.newGiftCode(giftCodeActivityCode);
        if (StringUtils.isBlank(giftCode)) {
            throw new ReadTimeServiceException("giftCode exhausted!");
        }
        UserGiftCode userGiftCode = new UserGiftCode();
        userGiftCode.setUserId(userId);
        userGiftCode.setActivityCode(giftCodeActivityCode);
        userGiftCode.setGiftCode(giftCode);
        userGiftCode.setEffectiveTime(effectiveTime);
        userGiftCode.setExpireTime(expireTime);
        userGiftCode.setType(type);
        userGiftCode.setStatus(0);
        userGiftCode.setRelatedId(giftCodeRelatedId);
        localUserGiftCodeService.add(userGiftCode);
        UserActivityRecord record = new UserActivityRecord(userId, activityCode, extraInfo, relatedId, status);
        record.setDeviceId(deviceId);
        userActivityRecordService.add(record);
        return userGiftCode.getId();
    }
}
