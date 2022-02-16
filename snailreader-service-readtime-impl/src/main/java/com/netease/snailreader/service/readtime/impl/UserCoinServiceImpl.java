package com.netease.snailreader.service.readtime.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.dubbo.config.annotation.Service;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.common.api.YunXinService;
import com.netease.snailreader.service.readtime.api.UserCoinService;
import com.netease.snailreader.service.readtime.api.entity.GrantCoinRequest;
import com.netease.snailreader.service.readtime.api.entity.UserCoinExpireInfo;
import com.netease.snailreader.service.readtime.api.entity.pay.BookExchangeInfo;
import com.netease.snailreader.service.readtime.api.entity.pay.CoinGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.service.BookExchangeService;
import com.netease.snailreader.service.readtime.impl.business.service.BookService;
import com.netease.snailreader.service.readtime.impl.business.service.CoinGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.ExpireReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserBalanceService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserCoinService;
import com.netease.snailreader.service.readtime.impl.business.service.PropertiesService;
import com.netease.snailreader.service.readtime.impl.business.service.UserCoinGrantService;
import com.netease.snailreader.service.readtime.impl.business.service.UserDeviceService;
import com.netease.snailreader.service.readtime.impl.business.service.UserService;
import com.netease.snailreader.service.readtime.impl.business.service.activity.UserActivityRecordService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.BookExchangeType;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PropertyName;
import com.netease.snailreader.service.readtime.impl.constant.UserBalanceGainWay;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinGainWay;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinType;
import com.netease.snailreader.service.readtime.impl.entity.Book;
import com.netease.snailreader.service.readtime.impl.entity.BookExchangeRecord;
import com.netease.snailreader.service.readtime.impl.entity.User;
import com.netease.snailreader.service.readtime.impl.entity.UserCoin;
import com.netease.snailreader.service.readtime.impl.entity.UserCoinGrant;
import com.netease.snailreader.service.readtime.impl.entity.UserDevice;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserActivityRecord;
import com.netease.snailreader.service.readtime.impl.task.UserCoinExpireTask;
import com.netease.snailreader.service.readtime.impl.util.PlatformUtil;

/**
 * @author baizhichao
 */
@Service
public class UserCoinServiceImpl implements UserCoinService {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(getClass());

    @Autowired
    @Qualifier("redisKvService")
    private KvService kvService;

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private PropertiesService propertiesService;

    @Autowired
    private LocalUserCoinService localUserCoinService;

    @Autowired
    private BookExchangeService bookExchangeService;

    @Autowired
    private CoinGoodService coinGoodService;

    @Autowired
    private LocalUserBalanceService localUserBalanceService;

    @Autowired
    private BookService bookService;

    @Autowired
    private UserActivityRecordService userActivityRecordService;

    @Autowired
    private UserDeviceService userDeviceService;

    @Autowired
    private UserService userService;

    @Autowired
    private YunXinService yunXinService;

    @Autowired
    private UserCoinGrantService userCoinGrantService;

    @Autowired
    private ExpireReadTimeService expireReadTimeService;

    private final Comparator<UserCoin> userCoinComparator = (o1, o2) -> {
        Integer coinType1 = o1.getCoinType();
        Integer coinType2 = o2.getCoinType();
        return coinType1.compareTo(coinType2);
    };

    @Override
    public int getPlatformCoin(long userId, String platform) throws ReadTimeServiceException {
        return localUserCoinService.getPlatformCoin(userId, platform, true);
    }

    @Override
    public Map<Integer, Integer> getPlatformCoinMap(long userId, String platform) throws ReadTimeServiceException {
        Map<Integer, UserCoin> coinMap = localUserCoinService.getPlatformUserCoinMap(userId, platform, true);
        Map<Integer, Integer> result = new HashMap<>();
        for (Map.Entry<Integer, UserCoin> entry : coinMap.entrySet()) {
            result.put(entry.getKey(), entry.getValue().getCoins());
        }
        return result;
    }

    @Override
    public Map<String, Integer> getPlatformCoinMap(long userId) throws ReadTimeServiceException {
        return localUserCoinService.getPlatformCoinMap(userId, true);
    }

    @Override
    @Deprecated
    public void exchangeBook(long userId, long bookId, int useCoins, String platform,
                             String deviceId) throws ReadTimeServiceException {
        exchangeBook(userId, bookId, useCoins, useCoins, platform, deviceId);
    }

    @Override
    @Deprecated
    public void exchangeBook(long userId, long bookId, int originalUseCoins, int finalUseCoins, String platform,
                             String deviceId) throws ReadTimeServiceException {
        BookExchangeInfo bookExchangeInfo = new BookExchangeInfo(bookId, originalUseCoins, finalUseCoins);
        exchangeBook(userId, Lists.newArrayList(bookExchangeInfo), platform, deviceId);
    }

    @Override
    public void exchangeBook(long userId, List<BookExchangeInfo> bookExchangeInfos, String platform,
                             String deviceId) throws ReadTimeServiceException {
        final int exchangeType = BookExchangeType.NORMAL.getIntValue();
        exchangeBook(userId, bookExchangeInfos, platform, deviceId, exchangeType);
    }

    @Override
    public void exchangeBook(final long userId, final List<BookExchangeInfo> bookExchangeInfos, final String platform,
                             final String deviceId, final int exchangeType) throws ReadTimeServiceException {
        Set<Long> bookIds = new HashSet<>();
        for (BookExchangeInfo info : bookExchangeInfos) {
            bookIds.add(info.getBookId());
        }
        Collection<Long> notExchangedBookIds = getNotExchangedBookIds(userId, bookIds);
        final List<BookExchangeInfo> notExchangedInfos = new ArrayList<>(bookExchangeInfos.size());
        for (BookExchangeInfo info : bookExchangeInfos) {
            if (notExchangedBookIds.contains(info.getBookId())) {
                notExchangedInfos.add(info);
            }
        }
        transactionSupport.doWithTransaction(() -> {
            for (BookExchangeInfo bookExchangeInfo : notExchangedInfos) {
                exchangeBookInternal(userId, bookExchangeInfo, platform, deviceId, exchangeType);
            }
        });
    }

    private void exchangeBookInternal(final long userId, final BookExchangeInfo bookExchangeInfo, final String platform,
                                      final String deviceId, final int exchangeType) {
        final long bookId = bookExchangeInfo.getBookId();
        final int originalUseCoins = bookExchangeInfo.getOriginalUseCoins();
        final int finalUseCoins = bookExchangeInfo.getFinalUseCoins();
        if (bookId < 0 || originalUseCoins < 0 || finalUseCoins < 0) {
            throw new ReadTimeServiceException("bookId < 0 || originalUseCoins < 0 || finalUseCoins < 0");
        }

        transactionSupport.doWithTransaction(() -> {
            int consumeCoins = finalUseCoins;
            int useCostCoins = 0;
            Map<Integer, Integer> consumeCoinMap = new HashMap<>();

            Map<Integer, UserCoin> userCoinMap = localUserCoinService.getPlatformUserCoinMap(userId, platform, false);
            List<UserCoin> userCoins = new ArrayList<>(userCoinMap.values());
            userCoins.sort(userCoinComparator);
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
            record.setExchangeType(exchangeType);
            record.setUseCoins(finalUseCoins);
            record.setUseCostCoins(useCostCoins);
            record.setOriginalUseCoins(originalUseCoins);
            long time = System.currentTimeMillis();
            record.setCreateTime(time);
            record.setUpdateTime(time);
            int count = bookExchangeService.addRecord(record);

            if (count == 1) {
                for (Map.Entry<Integer, Integer> entry : consumeCoinMap.entrySet()) {
                    int coinType = entry.getKey();
                    int gainCoins = -entry.getValue();
                    if (gainCoins == 0) {
                        continue;
                    }
                    int gainWay = UserCoinGainWay.EXCHANGE_BOOK.getIntValue();
                    String relatedId = String.valueOf(record.getId());
                    localUserCoinService.addUserCoins(userId, platform, coinType, gainCoins, gainWay, relatedId,
                                                      deviceId);
                }
            }
        });
    }

    @Override
    @Deprecated
    public void exchangeBookOfGivingAway(String activityCode, Integer days, Integer money, String tradeNo,
                                         Integer buyType, Integer userActivityStatus, Long userId, List<Long> bookIds,
                                         Integer exchangeType, String platform,
                                         String deviceId) throws ReadTimeServiceException {
        if (CollectionUtils.isEmpty(bookIds)) {
            return;
        }
        //对用户已经兑换过的电子书予以忽略
        Collection<Long> bookIdsNotExchanged = getNotExchangedBookIds(userId, bookIds);
        if (CollectionUtils.isEmpty(bookIdsNotExchanged)) {
            return;
        }
        Map<Long, Book> bookIdMapping = bookService.getBookMap(bookIdsNotExchanged);
        List<BookExchangeInfo> bookExchangeInfos = new ArrayList<>();
        for (Long bookId : bookIdsNotExchanged) {
            Book book = bookIdMapping.get(bookId);
            int originalUseCoins = book.getCostCoins();
            bookExchangeInfos.add(new BookExchangeInfo(bookId, originalUseCoins, 0));
        }

        Map<String, Object> activityExtraInfo = new HashMap<>();
        activityExtraInfo.put("days", days);
        activityExtraInfo.put("money", money);
        activityExtraInfo.put("tradeNo", tradeNo);
        activityExtraInfo.put("buyType", buyType);

        exchangeBookOfActivity(userId, bookExchangeInfos, platform, deviceId, exchangeType, activityCode,
                               activityExtraInfo, tradeNo, userActivityStatus);
    }

    /**
     * 获取指定userId的未兑换的bookId集合
     *
     * @param userId  指定userId
     * @param bookIds 指定的bookIds
     * @return 指定userId的未兑换的bookId集合
     */
    private Collection<Long> getNotExchangedBookIds(long userId, Collection<Long> bookIds) {
        List<BookExchangeRecord> exchangedBooks = bookExchangeService.getRecords(userId, bookIds);
        if (CollectionUtils.isEmpty(exchangedBooks)) {
            return bookIds;
        }

        Set<Long> exchangedBookIds = Sets.newHashSetWithExpectedSize(exchangedBooks.size());
        for (BookExchangeRecord exchangedBook : exchangedBooks) {
            exchangedBookIds.add(exchangedBook.getBookId());
        }

        return Sets.difference(new HashSet<>(bookIds), exchangedBookIds);
    }

    @Override
    public void exchangeBookOfActivity(final Long userId, final List<BookExchangeInfo> bookExchangeInfos,
                                       final String platform, final String deviceId, final Integer exchangeType,
                                       final String activityCode, final Map<String, Object> activityExtraInfo,
                                       final String userActivityRelatedId,
                                       final Integer userActivityStatus) throws ReadTimeServiceException {
        transactionSupport.doWithTransaction(() -> {
            for (BookExchangeInfo bookExchangeInfo : bookExchangeInfos) {
                exchangeBookInternal(userId, bookExchangeInfo, platform, deviceId, exchangeType);
            }

            String extraInfo = JacksonUtil.toString(activityExtraInfo);
            UserActivityRecord record = new UserActivityRecord(userId, activityCode, extraInfo, userActivityRelatedId,
                                                               userActivityStatus);
            record.setDeviceId(deviceId);
            userActivityRecordService.add(record);
        });
    }

    @Override
    public List<CoinGood> getGoods() throws ReadTimeServiceException {
        return coinGoodService.getAvailableGoods();
    }

    @Override
    public CoinGood getGood(long goodId) throws ReadTimeServiceException {
        return coinGoodService.getGood(goodId);
    }

    @Override
    public Map<Long, CoinGood> getGoodMap(Collection<Long> goodIds) {
        return coinGoodService.getGoodMap(goodIds);
    }

    @Override
    public void buy(final long userId, final CoinGood good, final String platform,
                    final String deviceId) throws ReadTimeServiceException {
        transactionSupport.doWithTransaction(() -> {
            String relatedId = UUID.randomUUID().toString() + "#" + good.getCoinGoodId();

            int coinType = UserCoinType.COSTLY.getIntValue();
            int gainCoins = good.getCoins();
            int coinGainWay = UserCoinGainWay.BALANCE_BUY.getIntValue();
            localUserCoinService.addUserCoins(userId, platform, coinType, gainCoins, coinGainWay, relatedId, deviceId);

            //会员用户购买蜗牛壳赠送等值免费蜗牛壳
            if (expireReadTimeService.getExpireTime(userId, true) > System.currentTimeMillis()) {
                coinType = UserCoinType.FREELY.getIntValue();
                coinGainWay = UserCoinGainWay.BUY_AWARD.getIntValue();
                localUserCoinService.addUserCoins(userId, platform, coinType, gainCoins, coinGainWay, relatedId,
                                                  deviceId);
            }

            int gainMoney = -good.getMoney();
            int balanceGainWay = UserBalanceGainWay.BUY_COIN.getIntValue();
            String description = UserBalanceGainWay.BUY_COIN.getDescription();
            localUserBalanceService.addUserBalance(userId, gainMoney, balanceGainWay, relatedId, description, platform,
                                                   deviceId, good.getCoinGoodId());
        });
    }

    @Override
    public void addShareReadUserCoin(final long userId, long shareReadId, int gainCoins, String platform,
                                     String deviceId) throws ReadTimeServiceException {
        String key = keyMaker.make("shareReadAwardLock", userId + "#" + shareReadId);
        try {
            int type = UserCoinType.FREELY.getIntValue();
            final int gainWay = UserCoinGainWay.SHARE_READ_AWARD.getIntValue();
            final String relatedId = String.valueOf(shareReadId);

            int count = kvService.incrCounter(key, 1, key1 -> {
                SqlQuery sqlQuery = new SqlQuery();
                sqlQuery.whereEquals("UserId", userId).andEquals("GainWay", gainWay).andEquals("RelatedId", relatedId);
                return localUserCoinService.countRecord(sqlQuery);
            });

            if (count <= 1) {
                localUserCoinService.addUserCoins(userId, platform, type, gainCoins, gainWay, relatedId, deviceId);
            }
        } finally {
            kvService.remove(key);
        }
    }

    @Override
    public void addShareReadFreeBook(long userId, long shareReadId, long bookId, String platform,
                                     String deviceId) throws ReadTimeServiceException {
        Collection<Long> notExchangedBookIds = getNotExchangedBookIds(userId, Collections.singletonList(bookId));
        if (notExchangedBookIds.isEmpty()) {
            return;
        }
        Book book = bookService.getBook(bookId);
        BookExchangeInfo exchangeInfo = new BookExchangeInfo(bookId, book.getCostCoins(), 0);
        int exchangeType = BookExchangeType.SHARE_READ_AWARD.getIntValue();
        exchangeBookInternal(userId, exchangeInfo, platform, deviceId, exchangeType);
    }

    @Override
    public void transferCoin(final long fromUserId, final long toUserId) throws ReadTimeServiceException {
        if (fromUserId == toUserId) {
            throw new IllegalArgumentException("fromUserId = toUserId");
        }

        if (propertiesService.get(fromUserId, PropertyName.TRANSFER_COIN) != null) {
            return;
        }

        logger.info("transfer coin from:{} to:{}", fromUserId, toUserId);

        transactionSupport.doWithTransaction(() -> {
            int totalCoin = 0;
            Map<String, Map<Integer, UserCoin>> userCoinMap = localUserCoinService.getUserCoinMap(fromUserId, false);
            for (String platform : userCoinMap.keySet()) {
                Map<Integer, UserCoin> coinMap = userCoinMap.get(platform);
                if (coinMap.isEmpty()) {
                    continue;
                }

                for (Integer coinType : coinMap.keySet()) {
                    int coin = coinMap.get(coinType).getCoins();
                    if (coin <= 0) {
                        continue;
                    }
                    totalCoin += coin;

                    UserCoinGainWay gainWay = UserCoinGainWay.TRANSFER_OUT;
                    localUserCoinService.addUserCoins(fromUserId, platform, coinType, -coin, gainWay.getIntValue(),
                                                      String.valueOf(toUserId), null);

                    gainWay = UserCoinGainWay.TRANSFER_IN;
                    localUserCoinService.addUserCoins(toUserId, platform, coinType, coin, gainWay.getIntValue(),
                                                      String.valueOf(fromUserId), null);
                }
            }
            propertiesService.set(fromUserId, PropertyName.TRANSFER_COIN, "true");
            return totalCoin;
        });
    }

    @Override
    public void copyExchange(long fromUserId, long toUserId, String platform) throws ReadTimeServiceException {
        if (fromUserId == toUserId) {
            throw new IllegalArgumentException("fromUserId = toUserId");
        }

        if (propertiesService.get(fromUserId, PropertyName.TRANSFER_BOOK_EXCHANGE) != null) {
            return;
        }

        long anchor = 0;
        for (; ; ) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, 1000);
            sqlPageQuery.whereEquals("UserId", fromUserId).andEquals("Status", 0).andGreaterThan("Id", anchor)
                        .orderAsc("Id");
            List<BookExchangeRecord> records = bookExchangeService.getRecords(sqlPageQuery);
            if (records.isEmpty()) {
                break;
            }

            anchor = records.get(records.size() - 1).getId();

            List<BookExchangeInfo> infos = records.stream().map((input) -> {
                BookExchangeInfo info = new BookExchangeInfo();
                info.setBookId(input.getBookId());
                info.setOriginalUseCoins(input.getOriginalUseCoins());
                info.setFinalUseCoins(0);
                return info;
            }).collect(Collectors.toList());

            int exchangeType = BookExchangeType.TRANSFER_COPY.getIntValue();
            exchangeBook(toUserId, infos, platform, null, exchangeType);

            if (records.size() < 1000) {
                break;
            }
        }

        propertiesService.set(fromUserId, PropertyName.TRANSFER_BOOK_EXCHANGE, "true");
    }

    @Override
    public void grantFreeCoins(long taskId, long userId, int grantCoins, String operator, String remark,
                               String message) throws ReadTimeServiceException {
        GrantCoinRequest request = new GrantCoinRequest().setTaskId(taskId).setUserId(userId).setGrantCoins(grantCoins)
                                                         .setOperator(operator).setRemark(remark).setMessage(message);
        grantFreeCoins(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grantFreeCoins(GrantCoinRequest request) throws ReadTimeServiceException {
        long taskId = request.getTaskId();
        long userId = request.getUserId();
        ClientPlatform clientPlatform = null;
        if (StringUtils.isNotBlank(request.getPlatform())) {//指定平台
            clientPlatform = ClientPlatform.parse(request.getPlatform());
        } else {//没有指定平台，使用最近登录平台
            UserDevice userDevice = userDeviceService.getLatestDevice(userId);
            if (userDevice == null) {
                logger.error("error find userDevice for task : {}, userId : {}", taskId, userId);
                return;
            }
            clientPlatform = userDevice.getClientPlatform();
        }
        if (clientPlatform == null) {
            logger.error("error find clientPlatform for task : {}, userId : {}", taskId, userId);
            return;
        }

        User user = userService.getUser(userId);
        if (user == null) {
            logger.error("error find user for task : {} , userId : {}", taskId, userId);
            return;
        }

        int coinType = UserCoinType.FREELY.getIntValue();
        String lockKey = keyMaker.make("grantFreeCoins", userId + "#" + taskId);
        if (!kvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.error("error get lockKey for task : {}, userId : {}", taskId, userId);
            return;
        }
        try {
            //查询此任务用户是否已经操作过
            SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andEquals("taskId", taskId);
            if (userCoinGrantService.count(sqlQuery) > 0) {
                return;
            }

            int grantCoins = request.getGrantCoins();
            if (grantCoins < 0) {
                String platform = PlatformUtil.toTradePlatform(clientPlatform.getStringValue());
                Map<Integer, UserCoin> userCoinMap = localUserCoinService.getPlatformUserCoinMap(userId, platform,
                                                                                                 false);
                UserCoin userCoin = userCoinMap.get(coinType);
                //若扣减平台没有免费蜗牛壳，则略过不扣减
                if (userCoin == null) {
                    logger.warn("not fount free coins to minus, task : {}, userId : {}", taskId, userId);
                    return;
                }
                //如果免费蜗牛壳不够扣减，则只扣减免费蜗牛壳部分
                if (userCoin.getCoins() + grantCoins < 0) {
                    grantCoins = -userCoin.getCoins();
                }
            }
            UserCoinGrant grant = new UserCoinGrant();
            grant.setUserId(userId);
            grant.setOperator(request.getOperator());
            grant.setRemark(request.getRemark());
            grant.setTaskId(taskId);
            userCoinGrantService.insert(grant);

            String relatedId = String.valueOf(grant.getId());
            int gainWay = UserCoinGainWay.BACKEND_GRANT.getIntValue();
            localUserCoinService.addUserCoins(userId, clientPlatform.getStringValue(), coinType, grantCoins, gainWay,
                                              relatedId, null);
            if (StringUtils.isNotBlank(request.getMessage())) {
                try {
                    yunXinService.sendMessage(CommonConfig.UserId.UUID_WXN, user.getUuid(), request.getMessage());
                } catch (IOException e) {
                    logger.error("error send message for task : {}, user : {}", taskId, userId);
                }
            }
        } finally {
            kvService.remove(lockKey);
        }
    }

    @Override
    public UserCoinExpireInfo getUserCoinExpireInfo(long userId, String platform) {
        long nextExpireTime = UserCoinExpireTask.getNextExpireTime(DateTime.now());
        long beforeTime = new DateTime(nextExpireTime).plusYears(-1).getMillis();
        int nextExpireCoins = localUserCoinService.getLeftFreeCoins(userId, platform, beforeTime);
        UserCoinExpireInfo expireInfo = new UserCoinExpireInfo();
        expireInfo.setUserId(userId);
        expireInfo.setPlatform(platform);
        expireInfo.setNextExpireTime(nextExpireTime);
        expireInfo.setNextExpireCoins(nextExpireCoins);
        return expireInfo;
    }
}
