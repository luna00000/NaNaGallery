package com.netease.snailreader.service.readtime.impl.task;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.task.ScheduledTask;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.common.api.YunXinService;
import com.netease.snailreader.service.readtime.impl.business.message.listener.user.UserMessageListener;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserCoinService;
import com.netease.snailreader.service.readtime.impl.business.service.PropertiesService;
import com.netease.snailreader.service.readtime.impl.business.service.UserService;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinGainWay;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinType;
import com.netease.snailreader.service.readtime.impl.entity.User;
import com.netease.snailreader.service.readtime.impl.entity.UserCoin;
import com.netease.snailreader.service.readtime.impl.util.BlockingExecutor;

/**
 * @author baizhichao
 */
@Component
public class UserCoinExpireTask implements UserMessageListener {
    private static final DateTime firstExpireTime =
            CommonConfig.DEV_MODE ? DateUtil.parseDateTime("2021-07-01 00:00:00")
                                  : DateUtil.parseDateTime("2022-01-01 00:00:00");

    private final Logger logger = LoggerFactory.getLogger("COIN");

    private final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(getClass());

    private final ExecutorService executorService = Executors.newFixedThreadPool(20);

    @Autowired
    @Qualifier("redisKvService")
    private KvService kvService;

    @Autowired
    private LocalUserCoinService localUserCoinService;

    @Autowired
    private YunXinService yunXinService;

    @Autowired
    private PropertiesService propertiesService;

    @Autowired
    private UserService userService;

    @Scheduled(cron = "0 0 0,4,12 1 1,7 ?")
    @ScheduledTask
    public void iphoneExpire() {
        DateTime now = DateTime.now();
        ClientPlatform platform = ClientPlatform.IPHONE;
        doExecute(platform, userCoin -> {
            doCoinExpire(userCoin.getUserId(), userCoin.getPlatform(), now);
        }, (userCoin, e) -> {
            logger.error("coin expire fail, userId:{}, platform:{}", userCoin.getUserId(), userCoin.getPlatform());
        });
    }

    @Scheduled(cron = "0 0 0,4,12 1 1,7 ?")
    @ScheduledTask
    public void androidExpire() {
        DateTime now = DateTime.now();
        ClientPlatform platform = ClientPlatform.ANDROID;
        doExecute(platform, userCoin -> {
            doCoinExpire(userCoin.getUserId(), userCoin.getPlatform(), now);
        }, (userCoin, e) -> {
            logger.error("coin expire fail, userId:{}, platform:{}", userCoin.getUserId(), userCoin.getPlatform());
        });
    }

    @Scheduled(cron = "0 0 6,10,14 28,29 12,6 ?")
    @ScheduledTask
    public void iphoneExpireNotify() {
        DateTime now = DateTime.now();
        if (!(now.getMonthOfYear() == 6 && now.getDayOfMonth() == 28) &&
            !(now.getMonthOfYear() == 12 && now.getDayOfMonth() == 29)) {
            return;
        }

        ClientPlatform platform = ClientPlatform.IPHONE;
        doExecute(platform, userCoin -> {
            doCoinExpireNotify(userCoin.getUserId(), userCoin.getPlatform(), now);
        }, (userCoin, e) -> {
            logger.error("coin expire notify fail, userId:{}, platform:{}", userCoin.getUserId(),
                         userCoin.getPlatform());
        });
    }

    @Scheduled(cron = "0 0 6,10,14 28,29 12,6 ?")
    @ScheduledTask
    public void androidExpireNotify() {
        DateTime now = DateTime.now();
        if (!(now.getMonthOfYear() == 6 && now.getDayOfMonth() == 28) &&
            !(now.getMonthOfYear() == 12 && now.getDayOfMonth() == 29)) {
            return;
        }

        ClientPlatform platform = ClientPlatform.ANDROID;
        doExecute(platform, userCoin -> {
            doCoinExpireNotify(userCoin.getUserId(), userCoin.getPlatform(), now);
        }, (userCoin, e) -> {
            logger.error("coin expire notify fail, userId:{}, platform:{}", userCoin.getUserId(),
                         userCoin.getPlatform());
        });
    }

    private void doExecute(ClientPlatform platform, Consumer<UserCoin> consumer,
                           BiConsumer<UserCoin, Exception> exceptionConsumer) {
        BlockingExecutor executor = new BlockingExecutor(10);
        executor.setExecutorService(executorService);

        long userId = 0;
        int limit = 1000;
        int coinType = UserCoinType.FREELY.getIntValue();
        while (true) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, limit).whereGreaterThan("userId", userId)
                                                                  .andEquals("platform", platform.getStringValue())
                                                                  .andEquals("CoinType", coinType)
                                                                  .andGreaterThan("Coins", 0).orderAsc("userId");
            sqlPageQuery.setPageLimit(false);
            List<UserCoin> userCoinList = localUserCoinService.getByPageQuery(sqlPageQuery);
            if (ObjectUtils.isEmpty(userCoinList)) {
                break;
            }

            for (UserCoin userCoin : userCoinList) {
                executor.execute(() -> {
                    for (int i = 0; i < 3; i++) {
                        try {
                            consumer.accept(userCoin);
                            break;
                        } catch (Exception e) {
                            exceptionConsumer.accept(userCoin, e);
                        }
                    }
                });
            }

            userId = userCoinList.get(userCoinList.size() - 1).getUserId();
            if (userCoinList.size() < limit) {
                break;
            }
        }
    }

    @Override
    public void onUserLogin(long userId, long loginAccountId, long time, JsonNode clientInfo) {
        if (clientInfo == null || clientInfo.isNull() || !clientInfo.has("protocolVersion") ||
            !clientInfo.has("clientPlatform") || !clientInfo.has("deviceId")) {
            return;
        }
        ClientPlatform clientPlatform = ClientPlatform.parse(clientInfo.get("clientPlatform").asText());
        if (clientPlatform == null) {
            return;
        }
        ClientPlatform tradePlatform = null;
        try {
            tradePlatform = clientPlatform.getTradePlatform();
        } catch (Exception ignore) {
        }
        if (tradePlatform == null) {
            return;
        }
        doCoinExpire(userId, tradePlatform.getStringValue(), DateTime.now());
    }

    private void doCoinExpire(long userId, String platform, DateTime time) {
        long preExpireTime = getPreExpireTime(time);
        if (preExpireTime <= 0) {
            return;
        }

        //超过两天不处理
        if ((time.getMillis() - preExpireTime) > DateConstants.MILLS_PER_DAY * 2) {
            return;
        }

        String key = keyMaker.make("coinExpireLock", userId + "#" + platform);
        if (kvService.getLock(key, DateConstants.SECONDS_FIVE_MINUTES)) {
            String relatedId = DateUtil.formatTime(preExpireTime, "yyyyMMdd");
            SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andEquals("platform", platform)
                                              .andEquals("gainWay", UserCoinGainWay.EXPIRE)
                                              .andEquals("relatedId", relatedId);
            if (localUserCoinService.countRecord(sqlQuery) > 0) {
                return;
            }

            long beforeTime = new DateTime(preExpireTime).plusYears(-1).getMillis();
            int leftCoins = localUserCoinService.getLeftFreeCoins(userId, platform, beforeTime);
            if (leftCoins > 0) {
                logger.info("coin expire, userId:{}, platform:{}, coins:{}", userId, platform, -leftCoins);
                localUserCoinService.addUserCoins(userId, platform, UserCoinType.FREELY.getIntValue(), -leftCoins,
                                                  UserCoinGainWay.EXPIRE.getIntValue(), relatedId, null);
            }
        }
    }

    private void doCoinExpireNotify(long userId, String platform, DateTime time) {
        long preExpireTime = getPreExpireTime(time);
        if (preExpireTime <= 0) {
            return;
        }

        String key = keyMaker.make("coinExpireNotifyLock", userId + "#" + platform);
        if (kvService.getLock(key, DateConstants.SECONDS_FIVE_MINUTES)) {
            String relatedId = DateUtil.formatTime(preExpireTime, "yyyyMMdd");
            String propertyName = String.format("COIN_EXPIRE_NOTIFY_%s_%s", platform, relatedId);
            if (propertiesService.get(userId, propertyName) != null) {
                return;
            }

            long beforeTime = new DateTime(preExpireTime).plusYears(-1).getMillis();
            int leftCoins = localUserCoinService.getLeftFreeCoins(userId, platform, beforeTime);
            if (leftCoins > 0) {
                User user = userService.getUser(userId);
                String message = String.format("你有%.2f蜗牛壳3天后就要过期了，请移步蜗牛壳页面查看并及时使用。", leftCoins / 100f);
                try {
                    yunXinService.sendMessage(CommonConfig.UserId.UUID_WELFARE, user.getUuid(), message);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

                logger.info("coin expire notify, userId:{}, platform:{}, coins:{}", userId, platform, leftCoins);
                propertiesService.insert(userId, propertyName, "1");
            }
        }
    }

    public static long getPreExpireTime(DateTime now) {
        if (now.isBefore(firstExpireTime)) {
            return 0;
        } else if (now.getMonthOfYear() < 7) { // 当年1.1 00:00:00
            return now.withMonthOfYear(1).withDayOfMonth(1).withMillisOfDay(0).getMillis();
        } else { //当年7.1 00:00:00
            return now.withMonthOfYear(7).withDayOfMonth(1).withMillisOfDay(0).getMillis();
        }
    }

    public static long getNextExpireTime(DateTime now) {
        if (now.isBefore(firstExpireTime)) {
            return firstExpireTime.getMillis();
        } else if (now.getMonthOfYear() < 7) { // 当年7.1 00:00:00
            return now.withMonthOfYear(7).withDayOfMonth(1).withMillisOfDay(0).getMillis();
        } else { //次年1.1 00:00:00
            return now.plusYears(1).withMonthOfYear(1).withDayOfMonth(1).withMillisOfDay(0).getMillis();
        }
    }
}
