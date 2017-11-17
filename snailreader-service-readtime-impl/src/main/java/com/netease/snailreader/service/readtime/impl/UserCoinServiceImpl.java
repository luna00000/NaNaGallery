package com.netease.snailreader.service.readtime.impl;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.UserCoinService;
import com.netease.snailreader.service.readtime.api.entity.pay.CoinGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.service.BookExchangeService;
import com.netease.snailreader.service.readtime.impl.business.service.CoinGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserBalanceService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserCoinService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.UserBalanceGainWay;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinGainWay;
import com.netease.snailreader.service.readtime.impl.entity.BookExchangeRecord;

/**
 * @author baizhichao
 */
@Service
public class UserCoinServiceImpl implements UserCoinService {

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private LocalUserCoinService localUserCoinService;

    @Autowired
    private BookExchangeService bookExchangeService;

    @Autowired
    private CoinGoodService coinGoodService;

    @Autowired
    private LocalUserBalanceService localUserBalanceService;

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

    @Override
    public List<CoinGood> getGoods() throws ReadTimeServiceException {
        return coinGoodService.getGoods();
    }

    @Override
    public CoinGood getGood(long goodId) throws ReadTimeServiceException {
        return coinGoodService.getGood(goodId);
    }

    @Override
    public void buy(final long userId, final CoinGood good, final String platform,
                    final String deviceId) throws ReadTimeServiceException {
        transactionSupport.doWithTransaction(new Runnable() {
            @Override
            public void run() {
                String relatedId = UUID.randomUUID().toString() + "#" + good.getCoinGoodId();

                int gainCoins = good.getCoins();
                int coinGainWay = UserCoinGainWay.BALANCE_BUY.getIntValue();
                localUserCoinService.addUserCoins(userId, gainCoins, coinGainWay, relatedId, platform, deviceId);

                int gainMoney = -good.getMoney();
                int balanceGainWay = UserBalanceGainWay.BUY_COIN.getIntValue();
                String description = UserBalanceGainWay.BUY_COIN.getDescription();
                localUserBalanceService
                        .addUserBalance(userId, gainMoney, balanceGainWay, relatedId, description, platform, deviceId);
            }
        });
    }
}
