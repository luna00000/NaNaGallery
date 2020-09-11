package com.netease.snailreader.service.readtime.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.base.Preconditions;
import com.netease.snailreader.common.component.message.SendMessage;
import com.netease.snailreader.service.readtime.api.UserBalanceService;
import com.netease.snailreader.service.readtime.api.entity.userBalance.UserBalanceRequest;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserBalanceService;
import com.netease.snailreader.service.readtime.impl.business.service.PropertiesService;
import com.netease.snailreader.service.readtime.impl.business.service.activity.UserActivityRecordService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.PropertyName;
import com.netease.snailreader.service.readtime.impl.constant.UserBalanceGainWay;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserActivityRecord;

/**
 * @author baizhichao
 */
@Service
public class UserBalanceServiceImpl implements UserBalanceService {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private LocalUserBalanceService localUserBalanceService;

    @Autowired
    private PropertiesService propertiesService;

    @Autowired
    private UserActivityRecordService userActivityRecordService;

    @Override
    public int getPlatformBalance(long userId, String platform) throws ReadTimeServiceException {
        return localUserBalanceService.getPlatformBalance(userId, platform, true);
    }

    @Override
    public Map<String, Integer> getPlatformBalanceMap(long userId) throws ReadTimeServiceException {
        return localUserBalanceService.getPlatformBalanceMap(userId, true);
    }

    @Override
    public void transferBalance(final long fromUserId, final long toUserId) throws ReadTimeServiceException {
        if (fromUserId == toUserId) {
            throw new IllegalArgumentException("fromUserId = toUserId");
        }

        if (propertiesService.get(fromUserId, PropertyName.TRANSFER_BALANCE) != null) {
            return;
        }

        logger.info("transfer balance from:{} to:{}", fromUserId, toUserId);

        transactionSupport.doWithTransaction(new Callable<Integer>() {
            @Override
            public Integer call() {
                int totalBalance = 0;
                Map<String, Integer> balanceMap = localUserBalanceService.getPlatformBalanceMap(fromUserId, false);
                for (Map.Entry<String, Integer> entry : balanceMap.entrySet()) {
                    int balance = entry.getValue();
                    if (balance <= 0) {
                        continue;
                    }
                    totalBalance += balance;

                    String platform = entry.getKey();
                    UserBalanceGainWay gainWay = UserBalanceGainWay.TRANSFER_OUT;
                    localUserBalanceService
                            .addUserBalance(fromUserId, -balance, gainWay.getIntValue(), String.valueOf(toUserId),
                                            gainWay.getDescription(), platform, null);

                    gainWay = UserBalanceGainWay.TRANSFER_IN;
                    localUserBalanceService
                            .addUserBalance(toUserId, balance, gainWay.getIntValue(), String.valueOf(fromUserId),
                                            gainWay.getDescription(), platform, null);
                }
                propertiesService.set(fromUserId, PropertyName.TRANSFER_BALANCE, "true");
                return totalBalance;
            }
        });
    }

    @Override
    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE, routingKey = "activity.paid", body = "#returnValue")
    public long activityPay(long userId, String activityCode, String deviceId, String extraInfo, String relatedId,
                            String payPlatform, int payMoney, String payDescription) {
        return activityPayV2(userId, activityCode, deviceId, extraInfo, relatedId, 0, payPlatform, payMoney,
                             payDescription);
    }

    @Override
    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE, routingKey = "activity.paid", body = "#returnValue")
    public long activityPayV2(final long userId, String activityCode, final String deviceId, String extraInfo,
                              String relatedId, int status, final String payPlatform, final int payMoney,
                              final String payDescription) {
        Preconditions.checkArgument(payMoney >= 0);

        final UserActivityRecord record = new UserActivityRecord();
        record.setUserId(userId);
        record.setActivityCode(activityCode);
        record.setDeviceId(deviceId);
        record.setExtraInfo(extraInfo);
        record.setRelatedId(relatedId);
        record.setStatus(status);
        long time = System.currentTimeMillis();
        record.setCreateTime(time);
        record.setUpdateTime(time);

        transactionSupport.doWithTransaction(() -> {
            userActivityRecordService.add(record);

            int gainMoney = -payMoney;
            UserBalanceGainWay gainWay;
            if (relatedId != null && relatedId.startsWith("GiftCode_")) {
                gainWay = UserBalanceGainWay.BUY_COUPON;
            } else {
                gainWay = UserBalanceGainWay.ACTIVITY_PAY;
            }
            String description = StringUtils.defaultIfBlank(payDescription, gainWay.getDescription());
            localUserBalanceService
                    .addUserBalance(userId, gainMoney, gainWay.getIntValue(), String.valueOf(record.getId()),
                                    description, payPlatform, deviceId);
        });

        return record.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE, routingKey = "activity.paid", body = "#returnValue")
    public List<Long> activityPay(List<UserBalanceRequest> requests) {
        List<Long> recordIds = new ArrayList<>();
        for (UserBalanceRequest request : requests) {
            recordIds.add(activityPayV2(request.getUserId(), request.getActivityCode(), request.getDeviceId(),
                                        request.getExtraInfo(), request.getRelatedId(), request.getStatus(),
                                        request.getPayPlatform(), request.getPayMoney(), request.getPayDescription()));
        }
        return recordIds;
    }

    @Override
    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE, routingKey = "userBalance.change", body = "#returnValue")
    public long changeBalance(long userId, int gainMoney, int gainWay, String relatedId, String description,
                              String platform, String deviceId) {
        return localUserBalanceService
                .addUserBalance(userId, gainMoney, gainWay, relatedId, description, platform, deviceId);
    }
}
