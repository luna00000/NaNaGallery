package com.netease.snailreader.service.readtime.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.UserCoinService;
import com.netease.snailreader.service.readtime.api.entity.pay.CoinGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.service.*;
import com.netease.snailreader.service.readtime.impl.business.service.activity.UserActivityRecordService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.BookExchangeType;
import com.netease.snailreader.service.readtime.impl.constant.UserBalanceGainWay;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinGainWay;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinType;
import com.netease.snailreader.service.readtime.impl.entity.Book;
import com.netease.snailreader.service.readtime.impl.entity.BookExchangeRecord;
import com.netease.snailreader.service.readtime.impl.entity.UserCoin;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserActivityRecord;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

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

    @Resource
    private BookService bookService;

    @Resource
    private UserActivityRecordService userActivityRecordService;

    private Comparator<UserCoin> userCoinComparator = new Comparator<UserCoin>() {
        @Override
        public int compare(UserCoin o1, UserCoin o2) {
            Integer coinType1 = o1.getCoinType();
            Integer coinType2 = o2.getCoinType();
            return coinType2.compareTo(coinType1);
        }
    };

    @Override
    public int getPlatformCoin(long userId, String platform) throws ReadTimeServiceException {
        return localUserCoinService.getPlatformCoin(userId, platform, true);
    }

    @Override
    public Map<String, Integer> getPlatformCoinMap(long userId) throws ReadTimeServiceException {
        return localUserCoinService.getPlatformCoinMap(userId, true);
    }

    @Override
    public void exchangeBook(final long userId, final long bookId, final int useCoins, final String platform,
                             final String deviceId) throws ReadTimeServiceException {
        exchangeBook(userId, bookId, useCoins, useCoins, platform, deviceId);
    }

    @Override
    public void exchangeBook(final long userId, final long bookId, final int originalUseCoins, final int finalUseCoins,
                             final String platform, final String deviceId) throws ReadTimeServiceException {
        if (finalUseCoins < 0) {
            throw new ReadTimeServiceException("finalUseCoins < 0");
        }

        transactionSupport.doWithTransaction(new Runnable() {
            @Override
            public void run() {
                int consumeCoins = finalUseCoins;
                int useCostCoins = 0;
                Map<Integer, Integer> consumeCoinMap = new HashMap<>();

                Map<Integer, UserCoin> userCoinMap = localUserCoinService
                        .getPlatformUserCoinMap(userId, platform, false);
                List<UserCoin> userCoins = new ArrayList<>(userCoinMap.values());
                Collections.sort(userCoins, userCoinComparator);
                for (UserCoin userCoin : userCoins) {
                    int coinType = userCoin.getCoinType();
                    UserCoinType userCoinType = UserCoinType.parse(coinType);
                    if (userCoinType == null) {
                        throw new IllegalStateException("unknown coin type:" + coinType);
                    }

                    if (userCoin.getCoins() >= consumeCoins) {
                        consumeCoinMap.put(coinType, consumeCoins);
                        if (userCoinType.isCost()) {
                            useCostCoins += consumeCoins;
                        }
                        consumeCoins = 0;
                    } else {
                        consumeCoinMap.put(coinType, userCoin.getCoins());
                        if (userCoinType.isCost()) {
                            useCostCoins += userCoin.getCoins();
                        }
                        consumeCoins -= userCoin.getCoins();
                    }

                    if (consumeCoins <= 0) {
                        break;
                    }
                }

                if (consumeCoins != 0) {
                    throw new IllegalStateException("unexpected consumeCoins != 0");
                }

                BookExchangeRecord record = new BookExchangeRecord();
                record.setUserId(userId);
                record.setBookId(bookId);
                record.setExchangeType(BookExchangeType.NORMAL.getIntValue());
                record.setUseCoins(finalUseCoins);
                record.setUseCostCoins(useCostCoins);
                record.setOriginalUseCoins(originalUseCoins);
                long time = System.currentTimeMillis();
                record.setCreateTime(time);
                record.setUpdateTime(time);
                bookExchangeService.addRecord(record);

                for (Map.Entry<Integer, Integer> entry : consumeCoinMap.entrySet()) {
                    int coinType = entry.getKey();
                    int gainCoins = -entry.getValue();
                    int gainWay = UserCoinGainWay.EXCHANGE_BOOK.getIntValue();
                    String relatedId = String.valueOf(record.getId());
                    localUserCoinService
                            .addUserCoins(userId, platform, coinType, gainCoins, gainWay, relatedId, deviceId);
                }
            }
        });
    }

    @Override
    public void exchangeBookOfGivingAway(final String activityCode, final Integer days, final Integer money, final String tradeNo, final Integer buyType, final Integer userActivityStatus,
                                         final Long userId, List<Long> bookIds, final Integer exchangeType, final Integer useCostCoins, final Integer finalUseCoins, String platform,
                                         String deviceId) throws ReadTimeServiceException {
        if (CollectionUtils.isEmpty(bookIds)) {
            return;
        }
        //对用户已经兑换过的电子书予以忽略
        final List<Long> bookIdsNotExchanged = getNotExchangedBookIds(userId, bookIds);
        if (CollectionUtils.isEmpty(bookIdsNotExchanged)) {
            return;
        }
        final Map<Long, Book> bookIdMapping = bookService.getBookMap(bookIdsNotExchanged);

        transactionSupport.doWithTransaction(new Runnable() {
            @Override
            public void run() {
                UserActivityRecord record = new UserActivityRecord(userId, activityCode,
                        JacksonUtil.toString(new ExtraInfo(days, money, tradeNo, buyType)), tradeNo,
                        userActivityStatus);
                userActivityRecordService.add(record);

                for (Long bookId : bookIdsNotExchanged) {
                    BookExchangeRecord exchangeRecord = new BookExchangeRecord();
                    exchangeRecord.setUserId(userId);
                    exchangeRecord.setBookId(bookId);
                    exchangeRecord.setExchangeType(exchangeType);
                    exchangeRecord.setUseCoins(finalUseCoins);
                    exchangeRecord.setUseCostCoins(useCostCoins);
                    Book book = bookIdMapping.get(bookId);
                    if (book != null) {
                        exchangeRecord.setOriginalUseCoins(book.getCostCoins());
                    }
                    long time = System.currentTimeMillis();
                    exchangeRecord.setCreateTime(time);
                    exchangeRecord.setUpdateTime(time);
                    try {
                        bookExchangeService.addRecord(exchangeRecord);
                    } catch (Exception e) {
                        throw new RuntimeException("exchangeBookOfGivingAway occur error ", e);
                    }
                }
            }
        });

    }

    /**
     * 获取指定userId的未兑换的bookId列表
     *
     * @param userId  指定userId
     * @param bookIds 指定的bookIds
     * @return 指定userId的未兑换的bookId列表
     */
    private List<Long> getNotExchangedBookIds(long userId, List<Long> bookIds) {
        List<BookExchangeRecord> exchangedBooks = bookExchangeService.getRecords(userId, bookIds);
        if (CollectionUtils.isEmpty(exchangedBooks)) {
            return bookIds;
        }

        Set<Long> exchangedBookIds = Sets.newHashSetWithExpectedSize(exchangedBooks.size());
        for (BookExchangeRecord exchangedBook : exchangedBooks) {
            exchangedBookIds.add(exchangedBook.getBookId());
        }

        Sets.SetView<Long> notExchangedBookIds = Sets.difference(new HashSet<>(bookIds), exchangedBookIds);
        return Lists.newArrayList(notExchangedBookIds);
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

                int coinType = UserCoinType.COSTLY.getIntValue();
                int gainCoins = good.getCoins();
                int coinGainWay = UserCoinGainWay.BALANCE_BUY.getIntValue();
                localUserCoinService
                        .addUserCoins(userId, platform, coinType, gainCoins, coinGainWay, relatedId, deviceId);

                int gainMoney = -good.getMoney();
                int balanceGainWay = UserBalanceGainWay.BUY_COIN.getIntValue();
                String description = UserBalanceGainWay.BUY_COIN.getDescription();
                localUserBalanceService
                        .addUserBalance(userId, gainMoney, balanceGainWay, relatedId, description, platform, deviceId);
            }
        });
    }

    @Data
    @NoArgsConstructor
    static class ExtraInfo {
        private Integer days;

        private Integer money;

        private String tradeNo;

        private Integer buyType;

        public ExtraInfo(Integer days, Integer money, String tradeNo, Integer buyType) {
            this.days = days;
            this.money = money;
            this.tradeNo = tradeNo;
            this.buyType = buyType;
        }
    }


}
