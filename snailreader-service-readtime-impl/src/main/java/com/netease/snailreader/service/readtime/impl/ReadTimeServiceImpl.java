package com.netease.snailreader.service.readtime.impl;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.message.SendMessage;
import com.netease.snailreader.service.readtime.api.ReadTimeService;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.business.facade.ReadTimeFacade;
import com.netease.snailreader.service.readtime.impl.business.service.ExpireReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserBalanceService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGrantService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeGainWay;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeType;
import com.netease.snailreader.service.readtime.impl.constant.UserBalanceGainWay;
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeGrant;

/**
 * @author baizhichao
 */
@Service
public class ReadTimeServiceImpl implements ReadTimeService {

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private LocalReadTimeService localReadTimeService;

    @Autowired
    private ExpireReadTimeService expireReadTimeService;

    @Autowired
    private ReadTimeGrantService readTimeGrantService;

    @Autowired
    private ReadDataAdapter readDataAdapter;

    @Autowired
    private ReadTimeFacade readTimeFacade;

    @Autowired
    private Delegate delegate;

    @Override
    public void addCountDownReadTime(long userId, int gainTimes, int gainWay, long nowTime, String relatedId,
                                     String platform, String deviceId, long startTime,
                                     long endTime) throws ReadTimeServiceException {
        ReadTime readTime = ReadTime
                .newInstance(userId, platform, deviceId, nowTime, gainWay, ReadTimeType.COUNT_DOWN, relatedId,
                             gainTimes, startTime, endTime);
        localReadTimeService.addReadTime(readTime);
    }

    @Override
    public void addDeadLineReadTime(long userId, int days, int gainWay, long nowTime, String relatedId, String platform,
                                    String deviceId) throws ReadTimeServiceException {
        readTimeFacade.addDeadLineReadTime(userId, days, gainWay, nowTime, relatedId, platform, deviceId);
    }

    @Override
    public void grantDeadLineReadTime(final Collection<Long> userIds, final int days, final String operator,
                                      final String remark) throws ReadTimeServiceException {
        transactionSupport.doWithTransaction(new Runnable() {
            @Override
            public void run() {
                long nowTime = System.currentTimeMillis();
                int gainWay = ReadTimeGainWay.AWARD.getIntValue();
                String platform = ClientPlatform.CLIENT.getStringValue();

                for (long userId : userIds) {
                    ReadTimeGrant grant = new ReadTimeGrant();
                    grant.setUserId(userId);
                    grant.setOperator(operator);
                    grant.setRemark(remark);
                    grant.setCreateTime(nowTime);
                    readTimeGrantService.addGrant(grant);

                    String relatedId = String.valueOf(grant.getId());
                    if (days > 0) {
                        readTimeFacade.addDeadLineReadTime(userId, days, gainWay, nowTime, relatedId, platform, null);
                    } else {
                        readTimeFacade
                                .takeBackDeadLineReadTime(userId, -days, gainWay, nowTime, relatedId, platform, null);
                    }
                }
            }
        });
    }

    @Override
    public int getCountDownReadTime(long userId, long nowTime) throws ReadTimeServiceException {
        return localReadTimeService.getCountDownReadTimes(userId, nowTime);
    }

    @Override
    public long getDeadLineReadTime(long userId) throws ReadTimeServiceException {
        return expireReadTimeService.getExpireTime(userId, true);
    }

    @Override
    public Map<Long, Long> getDeadLineReadTime(Collection<Long> userIds) throws ReadTimeServiceException {
        return expireReadTimeService.getExpireTimes(userIds);
    }

    @Override
    public int getLeftDayReadTimes(long userId, long nowTime) throws ReadTimeServiceException {
        return readDataAdapter.getLeftDayReadTimes(userId, nowTime);
    }

    @Override
    public int getDayReadWords(long userId, long nowTime) throws ReadTimeServiceException {
        return readDataAdapter.getDayReadWords(userId, nowTime);
    }

    @Override
    public int getDayReadTimes(long userId, long nowTime) throws ReadTimeServiceException {
        return readDataAdapter.getDayReadTimes(userId, nowTime);
    }

    @Override
    public int getTotalReadTimes(long userId) throws ReadTimeServiceException {
        return readDataAdapter.getTotalReadTimes(userId);
    }

    @Override
    public int getTotalLegacyReadTimes(long userId) throws ReadTimeServiceException {
        return readDataAdapter.getTotalLegacyReadTimes(userId);
    }

    @Override
    public int getTotalReadTimesWithLegacy(long userId) throws ReadTimeServiceException {
        return readDataAdapter.getTotalReadTimesWithLegacy(userId);
    }

    @Override
    public void copyLegacyReadTimes(long fromUserId, long toUserId) throws ReadTimeServiceException {
        readDataAdapter.copyLegacyReadTimes(fromUserId, toUserId);
    }

    @Override
    public void transferExpireReadTimes(long fromUserId, long toUserId) throws ReadTimeServiceException {
        readTimeFacade.transferExpireReadTimes(fromUserId, toUserId);
    }

    @Override
    public void buy(final long userId, final ReadTimeGood good, final String platform, final String deviceId,
                    final boolean isUnlock, final boolean autoBuy) throws ReadTimeServiceException {
        ReadTimeGainWay readTimeGainWay = ReadTimeGainWay.BALANCE_BUY;
        if (isUnlock) {
            readTimeGainWay = autoBuy ? ReadTimeGainWay.AUTO_UNLOCK_BUY : ReadTimeGainWay.UNLOCK_BUY;
        }
        UserBalanceGainWay balanceGainWay = UserBalanceGainWay.BUY_READ_TIME;
        if (isUnlock) {
            balanceGainWay = autoBuy ? UserBalanceGainWay.AUTO_UNLOCK_READ_TIME : UserBalanceGainWay.UNLOCK_READ_TIME;
        }
        delegate.buyReadTime(userId, good, platform, deviceId, readTimeGainWay, balanceGainWay);
    }

    @Service
    static class Delegate {

        @Autowired
        private ReadTimeFacade readTimeFacade;

        @Autowired
        private LocalUserBalanceService localUserBalanceService;

        @Transactional(rollbackFor = Exception.class)
        @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE, routingKey = "readtime.buy", body = "#returnValue")
        public Map<String, Object> buyReadTime(long userId, ReadTimeGood good, String platform, String deviceId,
                                               ReadTimeGainWay readTimeGainWay, UserBalanceGainWay balanceGainWay) {
            String relatedId = UUID.randomUUID().toString() + "#" + good.getGoodId();

            int days = good.getDays();
            long time = System.currentTimeMillis();
            readTimeFacade.addDeadLineReadTime(userId, days, readTimeGainWay.getIntValue(), time, relatedId, platform,
                                               deviceId);

            int gainMoney = -good.getMoney();

            int gainWay = balanceGainWay.getIntValue();
            String description = balanceGainWay.getDescription();
            if (balanceGainWay == UserBalanceGainWay.BUY_READ_TIME) {
                description = "购买" + days + "天时长";
            }
            localUserBalanceService
                    .addUserBalance(userId, gainMoney, gainWay, relatedId, description, platform, deviceId,
                                    good.getGoodId());
            Map<String, Object> map = new HashMap<>();
            map.put("userId", userId);
            map.put("relatedId", relatedId);
            return map;
        }
    }
}
