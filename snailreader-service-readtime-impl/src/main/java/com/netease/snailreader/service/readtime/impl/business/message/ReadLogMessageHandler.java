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
import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserCoinService;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.UserCoinGainWay;
import com.netease.snailreader.service.readtime.impl.util.JacksonUtil;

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

        JsonNode rootNode = JacksonUtil.readTree(body);
        try {
            long userId = rootNode.get("userId").asLong();
            JsonNode platformNode = rootNode.get("clientInfo.clientPlatform");
            if (platformNode == null) {
                return;
            }

            String platform = platformNode.asText();
            ClientPlatform clientPlatform = ClientPlatform.parse(platform);
            if (clientPlatform != ClientPlatform.ANDROID && clientPlatform != ClientPlatform.IPHONE) {
                return;
            }

            String deviceId = null;
            JsonNode deviceIdNode = rootNode.get("clientInfo.deviceId");
            if (deviceIdNode != null) {
                deviceId = deviceIdNode.asText(null);
            }

            doUserCoinCalc(userId, platform, deviceId);
        } catch (Exception e) {
            logger.error("error add user coins", e);
        }
    }

    private void doUserCoinCalc(final long userId, String platform, String deviceId) {
        int secondsPerHundredCoin = DateConstants.SECONDS_PER_HOUR;
        String key = keyMaker.make("leftReadTimes", userId);
        ValueSupplier<Void, Integer> supplier = new ValueSupplier<Void, Integer>() {
            @Override
            public Integer get(Void key) {
                int convertedTimes = localUserCoinService.getConvertedTimes(userId);
                return readDataAdapter.getTotalReadTimes(userId) - convertedTimes;
            }
        };

        int leftReadTimes = nkvService.incrCounter(key, 0, supplier);
        int hundredCoins = leftReadTimes / secondsPerHundredCoin;
        if (hundredCoins <= 0) {
            removeCache(key);
            return;
        }

        int consumeTimes = hundredCoins * secondsPerHundredCoin;
        nkvService.decrCounter(key, consumeTimes, supplier);
        //有效阅读时长转化为蜗牛壳没有相关id，相关id记录的是消耗的有效阅读时长（秒），防止后续因调整转换比例而丢失数据
        String relatedId = String.valueOf(consumeTimes);
        int gainCoins = hundredCoins * 100;
        int gainWay = UserCoinGainWay.READ_TIME_CONVERT.getIntValue();
        try {
            localUserCoinService.addUserCoins(userId, gainCoins, gainWay, relatedId, platform, deviceId);
        } finally {
            removeCache(key);
        }
    }

    private void removeCache(String key) {
        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
                break;
            }
        }
    }
}
