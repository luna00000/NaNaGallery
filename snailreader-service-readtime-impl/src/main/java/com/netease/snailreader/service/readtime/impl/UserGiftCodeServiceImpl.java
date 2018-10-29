package com.netease.snailreader.service.readtime.impl;

import java.util.Collection;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.UserGiftCodeService;
import com.netease.snailreader.service.readtime.impl.business.service.UserGiftCodeGrantService;
import com.netease.snailreader.service.readtime.impl.business.service.activity.GiftCodeService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserGiftCodeMapper;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserGiftCode;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserGiftCodeGrant;

@Service
public class UserGiftCodeServiceImpl implements UserGiftCodeService {

    @Autowired
    private GiftCodeService giftCodeService;

    @Autowired
    private UserGiftCodeMapper userGiftCodeMapper;

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private UserGiftCodeGrantService userGiftCodeGrantService;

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

    @Override
    public void grantUserGiftCode(final Collection<Long> userIds, final String activityCode, final int type,
                                  final long effectiveTime, final long expireTime, final String operator,
                                  final String remark) {
        transactionSupport.doWithTransaction(new Runnable() {
            @Override
            public void run() {
                for (long userId : userIds) {
                    long userGiftCodeId = addUserGiftCode(userId, activityCode, type, effectiveTime, expireTime);
                    UserGiftCodeGrant grant = new UserGiftCodeGrant();
                    grant.setOperator(operator);
                    grant.setRemark(remark);
                    grant.setUserGiftCodeId(userGiftCodeId);
                    grant.setUserId(userId);
                    userGiftCodeGrantService.insert(grant);
                }
            }
        });
    }
}
