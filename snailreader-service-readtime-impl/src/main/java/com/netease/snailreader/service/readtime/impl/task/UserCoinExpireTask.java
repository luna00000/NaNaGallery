package com.netease.snailreader.service.readtime.impl.task;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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
import com.netease.snailreader.service.readtime.impl.business.message.listener.user.UserMessageListener;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserCoinService;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinGainWay;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinType;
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

    @Scheduled(cron = "0 0 0,4,12 1 1,7 ?")
    @ScheduledTask
    public void iphoneExecute() {
        DateTime now = DateTime.now();
        doExecute(now, ClientPlatform.IPHONE.getStringValue());
    }

    @Scheduled(cron = "0 0 0,4,12 1 1,7 ?")
    @ScheduledTask
    public void androidExecute() {
        DateTime now = DateTime.now();
        doExecute(now, ClientPlatform.ANDROID.getStringValue());
    }

    private void doExecute(DateTime time, String platform) {
        BlockingExecutor executor = new BlockingExecutor(10);
        executor.setExecutorService(executorService);

        long userId = 0;
        int limit = 1000;
        int coinType = UserCoinType.FREELY.getIntValue();
        while (true) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, limit).whereGreaterThan("userId", userId)
                                                                  .andEquals("platform", platform)
                                                                  .andEquals("CoinType", coinType).orderAsc("userId");
            sqlPageQuery.setPageLimit(false);
            List<UserCoin> userCoinList = localUserCoinService.getByPageQuery(sqlPageQuery);
            if (ObjectUtils.isEmpty(userCoinList)) {
                break;
            }

            for (UserCoin userCoin : userCoinList) {
                if (userCoin.getCoins() <= 0) {
                    continue;
                }
                executor.execute(() -> {
                    for (int i = 0; i < 3; i++) {
                        try {
                            doCoinExpire(userCoin.getUserId(), platform, time);
                            break;
                        } catch (Exception e) {
                            logger.error("coin expire fail, userId:{}, platform:{}", userCoin.getUserId(), platform);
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
        if (clientPlatform == null || clientPlatform.getTradePlatform() == null) {
            return;
        }

        doCoinExpire(userId, clientPlatform.getTradePlatform().getStringValue(), DateTime.now());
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
        if (kvService.getLock(key, DateConstants.SECONDS_PER_MINUTE)) {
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
