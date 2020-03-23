package com.netease.snailreader.service.readtime.impl.business.message;

import java.util.Set;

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
    private static final long switchTime = CommonConfig.DEV_MODE ? 1555344000000L : 1555603200000L;

    @Autowired
    @Qualifier("unionKvService")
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
        String leftReadTimesKey = keyMaker.make("leftReadTimes", userId);
        try {
            int secondsPerHundredCoin = DateConstants.SECONDS_PER_HOUR;
            ValueSupplier<Void, Integer> supplier = key -> {
                int convertedTimes = localUserCoinService.getConvertedTimes(userId);
                if (System.currentTimeMillis() < switchTime) {
                    return readDataAdapter.getTotalReadTimes(userId) - convertedTimes;
                } else {
                    return readDataAdapter.getTotalReadTimes(userId) -
                           readDataAdapter.getTotalFreeReadTimes(userId, switchTime) - convertedTimes;
                }
            };

            int leftReadTimes = kvService.incrCounter(leftReadTimesKey, 0, supplier);
            int hundredCoins = leftReadTimes / secondsPerHundredCoin;
            if (hundredCoins <= 0) {
                return;
            }

            //使用nvk作为并发控制锁，当decr结果小于0时，nkv会抛出异常
            int consumeTimes = hundredCoins * secondsPerHundredCoin;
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
