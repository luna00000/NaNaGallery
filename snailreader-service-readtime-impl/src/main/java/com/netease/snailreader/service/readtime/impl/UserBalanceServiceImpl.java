package com.netease.snailreader.service.readtime.impl;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.UserBalanceService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserBalanceService;
import com.netease.snailreader.service.readtime.impl.business.service.PropertiesService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.PropertyName;
import com.netease.snailreader.service.readtime.impl.constant.UserBalanceGainWay;

/**
 * @author baizhichao
 */
@Service
public class UserBalanceServiceImpl implements UserBalanceService {

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private LocalUserBalanceService localUserBalanceService;

    @Autowired
    private PropertiesService propertiesService;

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
        if (propertiesService.get(fromUserId, PropertyName.TRANSFER_BALANCE) != null) {
            return;
        }

        transactionSupport.doWithTransaction(new Runnable() {
            @Override
            public void run() {
                Map<String, Integer> balanceMap = localUserBalanceService.getPlatformBalanceMap(fromUserId, false);
                for (Map.Entry<String, Integer> entry : balanceMap.entrySet()) {
                    int balance = entry.getValue();
                    if (balance <= 0) {
                        continue;
                    }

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
            }
        });
    }
}
