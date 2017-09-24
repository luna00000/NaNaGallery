package com.netease.snailreader.service.readtime.impl;

import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.api.LikeReadTimeService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.business.service.ExpireReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.PropertiesService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PropertyName;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeGainWay;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeType;
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;

/**
 * @author baizhichao
 */
@Service
public class LikeReadTimeServiceImpl implements LikeReadTimeService {

    @Autowired
    private LocalReadTimeService localReadTimeService;

    @Autowired
    private ExpireReadTimeService expireReadTimeService;

    @Autowired
    private PropertiesService propertiesService;

    @Autowired
    private ReadDataAdapter readDataAdapter;

    @Autowired
    private TransactionSupport transactionSupport;

    @Override
    public int consumeReadTime(long fromUserId, long toUserId, long likeRecordId) throws ReadTimeServiceException {
        if (toUserId <= 0 || fromUserId == toUserId) {
            return 0;
        }

        int consumeMinutes = propertiesService.getInt(PropertyName.LIKE_CONSUME_READTIME);
        if (consumeMinutes <= 0) {
            return 0;
        }

        long time = System.currentTimeMillis();
        int consumeSeconds = consumeMinutes * DateConstants.SECONDS_PER_MINUTE;
        if (!validateConsume(fromUserId, time, consumeSeconds)) {
            return 0;
        }

        String platform = ClientPlatform.CLIENT.getStringValue();
        String deviceId = "";
        String relatedId = String.valueOf(likeRecordId);
        ReadTimeType readTimeType = ReadTimeType.COUNT_DOWN;
        long startTime = DateUtil.getDayZeroTime(time).getMillis();
        long endTime = startTime + DateUtils.MILLIS_PER_DAY;

        final ReadTime fromReadTime = ReadTime
                .newInstance(fromUserId, platform, deviceId, time, ReadTimeGainWay.LIKE_CONSUME.getIntValue(),
                             readTimeType, relatedId, -consumeSeconds, startTime, endTime);
        final ReadTime toReadTime = ReadTime
                .newInstance(toUserId, platform, deviceId, time, ReadTimeGainWay.LIKE_INCOME.getIntValue(),
                             readTimeType, relatedId, consumeSeconds, startTime, endTime);
        transactionSupport.doWithTransaction(new Runnable() {
            @Override
            public void run() {
                localReadTimeService.addReadTime(fromReadTime);
                localReadTimeService.addReadTime(toReadTime);
            }
        });

        return consumeSeconds;
    }

    private boolean validateConsume(long userId, long time, int consumeReadTimes) {
        long expireReadTime = expireReadTimeService.getExpireReadTime(userId, true);
        if (expireReadTime > time) {
            int totalDayReadTimes = localReadTimeService.getCountDownReadTimes(userId, time);
            if (totalDayReadTimes >= consumeReadTimes) {
                return true;
            }

            //付费用户，看是否领取每日免费时长，未领取的增加每日免费时长
            long startTime = DateUtil.getDayZeroTime(time).getMillis();
            long endTime = startTime + DateUtils.MILLIS_PER_DAY;
            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.whereEquals("UserId", userId).andEquals("GainWay", ReadTimeGainWay.DAILY_GIFT)
                    .andGreaterThanEquals("CreateTime", startTime).andLessThan("CreateTime", endTime);
            int count = localReadTimeService.countBySqlQuery(sqlQuery);
            if (count > 0) {
                return false;
            }

            int freeSeconds = propertiesService.getInt(PropertyName.CLIENT_FREE_TIME_EVERY_DAY) *
                              DateConstants.SECONDS_PER_MINUTE;
            return (totalDayReadTimes + freeSeconds) >= consumeReadTimes;
        } else {
            int leftDayReadTimes = readDataAdapter.getLeftDayReadTimes(userId, time);
            return leftDayReadTimes >= consumeReadTimes;
        }
    }
}
