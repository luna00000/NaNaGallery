package com.netease.snailreader.service.readtime.impl;

import java.util.Collection;

import org.apache.dubbo.config.annotation.Service;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.service.readtime.api.UserGiftCodeService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.facade.UserGiftCodeFacade;
import com.netease.snailreader.service.readtime.impl.business.service.UserGiftCodeGrantService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserGiftCodeGrant;

@Service
public class UserGiftCodeServiceImpl implements UserGiftCodeService {
    @Autowired
    private UserGiftCodeFacade userGiftCodeFacade;

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private UserGiftCodeGrantService userGiftCodeGrantService;

    @Override
    public long addUserGiftCode(long userId, String activityCode, int type, long effectiveTime, long expireTime,
                                String relatedId) throws ReadTimeServiceException {
        return userGiftCodeFacade.addUserGiftCode(userId, activityCode, type, effectiveTime, expireTime, relatedId);
    }

    @Override
    public long addActivityUserGiftCode(long userId, String giftCodeActivityCode, int type, long effectiveTime,
                                        long expireTime, String giftCodeRelatedId, String activityCode, int status,
                                        String relatedId, String deviceId,
                                        String extraInfo) throws ReadTimeServiceException {
        return userGiftCodeFacade.addActivityUserGiftCode(userId, giftCodeActivityCode, type, effectiveTime, expireTime,
                                                          giftCodeRelatedId, activityCode, status, relatedId, deviceId,
                                                          extraInfo);
    }

    @Override
    public void grantUserGiftCode(final Collection<Long> userIds, final String activityCode, final int type,
                                  final long effectiveTime, final long expireTime, final String operator,
                                  final String remark) throws ReadTimeServiceException {
        transactionSupport.doWithTransaction(new Runnable() {
            @Override
            public void run() {
                for (long userId : userIds) {
                    long userGiftCodeId = userGiftCodeFacade
                            .addUserGiftCode(userId, activityCode, type, effectiveTime, expireTime, null);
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
