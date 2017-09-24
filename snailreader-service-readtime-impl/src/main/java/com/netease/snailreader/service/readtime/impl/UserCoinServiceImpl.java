package com.netease.snailreader.service.readtime.impl;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.UserCoinService;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.service.BookExchangeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserCoinService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinGainWay;
import com.netease.snailreader.service.readtime.impl.entity.BookExchangeRecord;

/**
 * @author baizhichao
 */
@Service
public class UserCoinServiceImpl implements UserCoinService {

    @Autowired
    private LocalUserCoinService localUserCoinService;

    @Autowired
    private BookExchangeService bookExchangeService;

    @Autowired
    private TransactionSupport transactionSupport;

    @Override
    public int getPlatformCoin(long userId, String platform) throws ReadTimeServiceException {
        return localUserCoinService.getPlatformCoin(userId, platform, true);
    }

    @Override
    public Map<String, Integer> getPlatformCoinMap(long userId) throws ReadTimeServiceException {
        return localUserCoinService.getPlatformCoinMap(userId, true);
    }

    @Override
    public void exchangeBook(final long userId, final long bookId, final int costCoins, final String platform,
                             final String deviceId) throws ReadTimeServiceException {
        if (costCoins < 0) {
            throw new ReadTimeServiceException("costCoins can not less than 0");
        }

        transactionSupport.doWithTransaction(new Runnable() {
            @Override
            public void run() {
                BookExchangeRecord record = new BookExchangeRecord();
                record.setUserId(userId);
                record.setBookId(bookId);
                record.setUseCoins(costCoins);
                long time = System.currentTimeMillis();
                record.setCreateTime(time);
                record.setUpdateTime(time);
                bookExchangeService.addRecord(record);

                int gainCoins = -costCoins;
                int gainWay = UserCoinGainWay.EXCHANGE_BOOK.getIntValue();
                String relatedId = String.valueOf(record.getId());
                localUserCoinService.addUserCoins(userId, gainCoins, gainWay, relatedId, platform, deviceId);
            }
        });
    }
}
