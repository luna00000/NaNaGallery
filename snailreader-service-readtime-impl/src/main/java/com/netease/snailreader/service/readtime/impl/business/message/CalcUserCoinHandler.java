package com.netease.snailreader.service.readtime.impl.business.message;

import java.util.Set;

import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.component.adapter.ValueSupplier;
import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.common.util.VersionUtil;
import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.business.message.listener.readlog.ReadLogMessageListenerAdapter;
import com.netease.snailreader.service.readtime.impl.business.message.listener.user.UserMessageListener;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserCoinService;
import com.netease.snailreader.service.readtime.impl.business.service.PropertiesService;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PropertyName;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinGainWay;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinType;
import com.netease.snailreader.service.readtime.impl.util.PlatformUtil;

/**
 * @author baizhichao
 */
@Service
public class CalcUserCoinHandler extends ReadLogMessageListenerAdapter implements UserMessageListener {
    private static final Logger logger = LoggerFactory.getLogger(CalcUserCoinHandler.class);

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(CalcUserCoinHandler.class);

    //切换蜗牛壳获取规则的时间：免费阅读的时长，不计入蜗牛壳
    private static final long switchTime =
            CommonConfig.DEV_MODE ? DateUtil.parseDateTime("2019-04-16 00:00:00").getMillis()
                                  : DateUtil.parseDateTime("2019-04-19 00:00:00").getMillis();

    //一小时一个蜗牛壳
    private static final int SECONDS_PER_HUNDRED_COIN = DateConstants.SECONDS_PER_HOUR;

    //切换蜗牛壳获取规则的时间：限制每周获取蜗牛壳数
    private static final long switchTime2 =
            CommonConfig.DEV_MODE ? DateUtil.parseDateTime("2021-05-24 00:00:00").getMillis()
                                  : DateUtil.parseDateTime("2021-06-14 00:00:00").getMillis();

    //每周不能超过10个蜗牛壳，测试环境2
    private static final int MAX_CONVERTED_TIMES_PER_WEEK =
            CommonConfig.DEV_MODE ? 2 * SECONDS_PER_HUNDRED_COIN : 10 * SECONDS_PER_HUNDRED_COIN;

    @Autowired
    @Qualifier("redisKvService")
    private KvService kvService;

    @Autowired
    private ReadDataAdapter readDataAdapter;

    @Autowired
    private LocalUserCoinService localUserCoinService;

    @Autowired
    private PropertiesService propertiesService;

    @Override
    public void onReadLogAdd(long userId, Set<Long> bookIds, JsonNode clientInfo, long time) {
        try {
            if (clientInfo == null || clientInfo.isNull() || !clientInfo.has("protocolVersion") ||
                !clientInfo.has("clientPlatform") || !clientInfo.has("deviceId")) {
                return;
            }

            if (VersionUtil.isLtVersion(clientInfo.get("protocolVersion").asText(), "1.0.5")) {
                return;
            }

            ClientPlatform clientPlatform = ClientPlatform.parse(clientInfo.get("clientPlatform").asText());
            if (!PlatformUtil.supportCoinFeature(clientPlatform)) {
                return;
            }

            String deviceId = clientInfo.get("deviceId").asText();
            doUserCoinCalc(userId, clientPlatform, deviceId);
        } catch (Exception e) {
            logger.warn("error add user coins, userId:{}", userId, e);
        }
    }

    @Override
    public void onUserLogin(long userId, long loginAccountId, long time, JsonNode clientInfo) {
        try {
            if (clientInfo == null || clientInfo.isNull() || !clientInfo.has("protocolVersion") ||
                !clientInfo.has("clientPlatform") || !clientInfo.has("deviceId")) {
                return;
            }

            if (VersionUtil.isLtVersion(clientInfo.get("protocolVersion").asText(), "1.0.5")) {
                return;
            }

            ClientPlatform clientPlatform = ClientPlatform.parse(clientInfo.get("clientPlatform").asText());
            if (!PlatformUtil.supportCoinFeature(clientPlatform)) {
                return;
            }

            boolean flag = propertiesService.getBoolean(userId, PropertyName.INIT_COIN_1_3_0, false);
            if (flag) {
                return;
            }

            if (!kvService.getLock(keyMaker.make("initLock", userId), DateConstants.SECONDS_PER_MINUTE)) {
                return;
            }

            String deviceId = clientInfo.get("deviceId").asText();
            doUserCoinCalc(userId, clientPlatform, deviceId);

            propertiesService.set(userId, PropertyName.INIT_COIN_1_3_0, true);
        } catch (Exception e) {
            logger.warn("error init user coins, userId:{}", userId, e);
        }
    }

    private void doUserCoinCalc(final long userId, ClientPlatform clientPlatform, String deviceId) {
        DateTime dateTime = DateTime.now();
        long now = dateTime.getMillis();

        String leftReadTimesKey = keyMaker.make("leftReadTimes", userId + "#" + dateTime.getWeekOfWeekyear());
        try {
            ValueSupplier<Void, Integer> supplier = key -> {
                if (now >= switchTime2) { // 每周兑换蜗牛壳限制
                    String reachLimitKey = keyMaker.make("reachCoinLimit", userId + "#" + dateTime.getWeekOfWeekyear());
                    if (kvService.get(reachLimitKey) != null) {
                        return 0;
                    }

                    int convertedTimes = localUserCoinService.getWeekConvertedTimes(userId, now);
                    if (convertedTimes >= MAX_CONVERTED_TIMES_PER_WEEK) {
                        kvService.set(reachLimitKey, "true", DateConstants.SECONDS_PER_DAY);
                        return 0;
                    }

                    //周一0点开始计算
                    long fromTime = dateTime.withDayOfWeek(1).withMillisOfDay(0).getMillis();
                    int leftReadTimes = readDataAdapter.getTotalReadTimesAfter(userId, fromTime) -
                                        readDataAdapter.getTotalFreeReadTimes(userId, fromTime) - convertedTimes;
                    leftReadTimes = Math.min(leftReadTimes, MAX_CONVERTED_TIMES_PER_WEEK - convertedTimes);
                    return leftReadTimes;
                } else if (now >= switchTime) { // 免费时长限制
                    int convertedTimes = localUserCoinService.getConvertedTimes(userId);
                    return readDataAdapter.getTotalReadTimes(userId) -
                           readDataAdapter.getTotalFreeReadTimes(userId, switchTime) - convertedTimes;
                } else {
                    int convertedTimes = localUserCoinService.getConvertedTimes(userId);
                    return readDataAdapter.getTotalReadTimes(userId) - convertedTimes;
                }
            };

            int leftReadTimes = kvService.incrCounter(leftReadTimesKey, 0, supplier);
            int hundredCoins = leftReadTimes / SECONDS_PER_HUNDRED_COIN;
            if (hundredCoins <= 0) {
                return;
            }

            //使用nvk作为并发控制锁，当decr结果小于0时，nkv会抛出异常
            int consumeTimes = hundredCoins * SECONDS_PER_HUNDRED_COIN;
            kvService.decrCounter(leftReadTimesKey, consumeTimes, supplier);

            String platform = clientPlatform.getStringValue();
            int coinType = UserCoinType.FREELY.getIntValue();
            int gainCoins = hundredCoins * 100;
            int gainWay = UserCoinGainWay.READ_TIME_CONVERT.getIntValue();
            //有效阅读时长转化为蜗牛壳没有相关id，相关id记录的是消耗的有效阅读时长（秒），防止后续因调整转换比例而丢失数据
            String relatedId = String.valueOf(consumeTimes);
            localUserCoinService.addUserCoins(userId, platform, coinType, gainCoins, gainWay, relatedId, deviceId);
        } finally {
            for (int i = 0; i < 3; i++) {
                if (kvService.remove(leftReadTimesKey)) {
                    break;
                }
            }
        }
    }
}
