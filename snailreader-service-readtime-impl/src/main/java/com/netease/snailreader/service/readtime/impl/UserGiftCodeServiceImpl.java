package com.netease.snailreader.service.readtime.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.UserGiftCodeService;
import com.netease.snailreader.service.readtime.impl.business.service.activity.GiftCodeService;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserGiftCodeMapper;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserGiftCode;

@Service
public class UserGiftCodeServiceImpl implements UserGiftCodeService {

    @Autowired
    private GiftCodeService giftCodeService;

    @Autowired
    private UserGiftCodeMapper userGiftCodeMapper;

    @Override
    public long addUserGiftCode(long userId, String activityCode, int type, long effectiveTime, long expireTime) {
        String giftCode = giftCodeService.newGiftCode(activityCode);
        UserGiftCode userGiftCode = new UserGiftCode();
        userGiftCode.setUserId(userId);
        userGiftCode.setActivityCode(activityCode);
        userGiftCode.setGiftCode(giftCode);
        userGiftCode.setEffectiveTime(effectiveTime);
        userGiftCode.setExpireTime(expireTime);
        userGiftCode.setType(type);
        userGiftCode.setStatus(0);
        userGiftCode.setCreateTime(System.currentTimeMillis());
        userGiftCodeMapper.addCoupon(userGiftCode);
        return userGiftCode.getId();
    }
}
