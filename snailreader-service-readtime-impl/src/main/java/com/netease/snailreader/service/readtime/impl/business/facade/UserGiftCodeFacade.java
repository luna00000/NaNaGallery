package com.netease.snailreader.service.readtime.impl.business.facade;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.business.service.LocalUserGiftCodeService;
import com.netease.snailreader.service.readtime.impl.business.service.activity.GiftCodeService;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserGiftCode;

@Service
public class UserGiftCodeFacade {
    @Autowired
    private GiftCodeService giftCodeService;

    @Autowired
    private LocalUserGiftCodeService localUserGiftCodeService;

    public long addUserGiftCode(long userId, String activityCode, int type, long effectiveTime, long expireTime,
                                String relatedId) {
        String giftCode = giftCodeService.newGiftCode(activityCode);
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
}
