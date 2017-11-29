package com.netease.snailreader.service.readtime.impl;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.Callable;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.util.CollectionUtil;
import com.netease.snailreader.service.common.api.YunXinService;
import com.netease.snailreader.service.readtime.api.UserBalanceService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserBalanceService;
import com.netease.snailreader.service.readtime.impl.business.service.PropertiesService;
import com.netease.snailreader.service.readtime.impl.business.service.UserService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.PropertyName;
import com.netease.snailreader.service.readtime.impl.constant.UserBalanceGainWay;
import com.netease.snailreader.service.readtime.impl.entity.User;

/**
 * @author baizhichao
 */
@Service
public class UserBalanceServiceImpl implements UserBalanceService {

    private static final Logger logger = LoggerFactory.getLogger(UserBalanceServiceImpl.class);

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private LocalUserBalanceService localUserBalanceService;

    @Autowired
    private PropertiesService propertiesService;

    @Autowired
    private UserService userService;

    @Autowired
    private YunXinService yunXinService;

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

        int transferBalance = transactionSupport.doWithTransaction(new Callable<Integer>() {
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

        sendNotify(fromUserId, toUserId, transferBalance);
    }

    private void sendNotify(long fromUserId, long toUserId, int transferBalance) {
        if (transferBalance <= 0) {
            return;
        }
        try {
            Map<Long, User> userMap = userService.getUserMap(CollectionUtil.createSet(fromUserId, toUserId));
            User fromUser = userMap.get(fromUserId);
            User toUser = userMap.get(toUserId);
            String money = String.format("%.2f", transferBalance * 1.0 / 100);

            String fromMsg = String.format("账号余额迁移成功，当前账号下的%s元余额已经迁移到账号：%s 下。", money, toUser.getNickName());
            sendNotify(fromUser, fromMsg);

            String toMsg = String.format("账号余额迁移成功，匿名状态下的%s元余额已经迁移至当前账号下。", money);
            sendNotify(toUser, toMsg);
        } catch (Exception e) {
            logger.error("send notify error, fromUserId:{}, toUserId:{}", fromUserId, toUserId, e);
        }
    }

    private void sendNotify(User user, String msg) {
        if (StringUtils.isBlank(msg)) {
            return;
        }

        for (int i = 0; i < 3; i++) {
            try {
                yunXinService.sendMessage(CommonConfig.UserId.UUID_WXN, user.getUuid(), msg);
                return;
            } catch (IOException ignore) {
            }
        }
    }

    public static void main(String[] args) {
        System.out.println(String.format("%.2f", 5000 * 1.0 / 100));
    }
}
