package com.netease.snailreader.service.readtime.impl.business.message;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.component.adapter.ValueSupplier;
import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserCoinService;
import com.netease.snailreader.service.readtime.impl.business.service.PropertiesService;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PropertyName;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinGainWay;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinType;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.util.PlatformUtil;

/**
 * @author baizhichao
 */
@Service
public class ReadLogMessageHandler {
    private static final Logger logger = LoggerFactory.getLogger(ReadLogMessageHandler.class);

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(ReadLogMessageHandler.class);

    @Autowired
    private NkvService nkvService;

    @Autowired
    private ReadDataAdapter readDataAdapter;

    @Autowired
    private LocalUserCoinService localUserCoinService;

    @Autowired
    private PropertiesService propertiesService;

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.ReadLogMessageHandler.addUserCoins",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "readlog.add"))
    public void addUserCoins(Message message) {
        String body = new String(message.getBody());
        if (logger.isDebugEnabled()) {
            logger.debug("handler message add user coins, message:{}", body);
        }

        try {
            JsonNode rootNode = JacksonUtil.readTree(body);
            long userId = rootNode.get("userId").asLong();

            JsonNode clientInfoNode = rootNode.get("clientInfo");
            if (clientInfoNode == null || clientInfoNode.isNull()) {
                return;
            }

            ClientInfo clientInfo = JacksonUtil.treeToValue(clientInfoNode, ClientInfo.class);
            if (clientInfo.isProtocolLtVersion("1.0.5")) {
                return;
            }

            ClientPlatform clientPlatform = clientInfo.getClientPlatform();
            if (!PlatformUtil.supportCoinFeature(clientPlatform)) {
                return;
            }

            String deviceId = clientInfo.getDeviceId();
            doUserCoinCalc(userId, clientPlatform, deviceId);
        } catch (Exception e) {
            logger.error("error add user coins, message:{}", body, e);
        }
    }

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.ReadLogMessageHandler.initUserCoins",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "user.login"))
    public void initUserCoins(Message message) {
        String body = new String(message.getBody());
        if (logger.isDebugEnabled()) {
            logger.debug("handler message init user coins, message:{}", body);
        }

        try {
            JsonNode rootNode = JacksonUtil.readTree(body);
            long userId = rootNode.get("userId").asLong();

            JsonNode clientInfoNode = rootNode.get("clientInfo");
            if (clientInfoNode == null || clientInfoNode.isNull()) {
                return;
            }

            ClientInfo clientInfo = JacksonUtil.treeToValue(clientInfoNode, ClientInfo.class);
            if (clientInfo.isProtocolLtVersion("1.0.5")) {
                return;
            }

            ClientPlatform clientPlatform = clientInfo.getClientPlatform();
            if (!PlatformUtil.supportCoinFeature(clientPlatform)) {
                return;
            }

            boolean flag = propertiesService.getBoolean(userId, PropertyName.INIT_COIN_1_3_0, false);
            if (flag) {
                return;
            }

            if (!nkvService.getLock(keyMaker.make("initLock", userId), DateConstants.SECONDS_PER_MINUTE)) {
                return;
            }

            String deviceId = clientInfo.getDeviceId();
            doUserCoinCalc(userId, clientPlatform, deviceId);

            propertiesService.set(userId, PropertyName.INIT_COIN_1_3_0, true);
        } catch (Exception e) {
            logger.error("error init user coins, message:{}", body, e);
        }
    }

    private void doUserCoinCalc(final long userId, ClientPlatform clientPlatform, String deviceId) {
        String requestCountKey = keyMaker.make("requestCount", userId);
        nkvService.incrCounter(requestCountKey, 1, 0);

        String leftReadTimesKey = keyMaker.make("leftReadTimes", userId);
        try {
            int secondsPerHundredCoin = DateConstants.SECONDS_PER_HOUR;
            ValueSupplier<Void, Integer> supplier = new ValueSupplier<Void, Integer>() {
                @Override
                public Integer get(Void key) {
                    int convertedTimes = localUserCoinService.getConvertedTimes(userId);
                    return readDataAdapter.getTotalReadTimes(userId) - convertedTimes;
                }
            };

            int leftReadTimes = nkvService.incrCounter(leftReadTimesKey, 0, supplier);
            int hundredCoins = leftReadTimes / secondsPerHundredCoin;
            if (hundredCoins <= 0) {
                return;
            }

            //使用nvk作为并发控制锁，当decr结果小于0时，nkv会抛出异常
            int consumeTimes = hundredCoins * secondsPerHundredCoin;
            nkvService.decrCounter(leftReadTimesKey, consumeTimes, supplier);

            String platform = clientPlatform.getStringValue();
            int coinType = UserCoinType.FREELY.getIntValue();
            int gainCoins = hundredCoins * 100;
            int gainWay = UserCoinGainWay.READ_TIME_CONVERT.getIntValue();
            //有效阅读时长转化为蜗牛壳没有相关id，相关id记录的是消耗的有效阅读时长（秒），防止后续因调整转换比例而丢失数据
            String relatedId = String.valueOf(consumeTimes);
            localUserCoinService.addUserCoins(userId, platform, coinType, gainCoins, gainWay, relatedId, deviceId);
        } finally {
            if (nkvService.decrCounter(requestCountKey, 1, 1) == 0) {
                for (int i = 0; i < 3; i++) {
                    if (nkvService.remove(leftReadTimesKey)) {
                        break;
                    }
                }
            }
        }
    }
}
