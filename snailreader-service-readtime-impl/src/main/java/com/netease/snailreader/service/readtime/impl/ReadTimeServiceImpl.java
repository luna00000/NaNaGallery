package com.netease.snailreader.service.readtime.impl;

import java.io.IOException;
import java.time.Duration;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.component.message.SendMessage;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.common.api.YunXinService;
import com.netease.snailreader.service.readtime.api.ReadTimeService;
import com.netease.snailreader.service.readtime.api.entity.pay.BuyReadTimeRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.OutBuyRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.business.facade.ReadTimeFacade;
import com.netease.snailreader.service.readtime.impl.business.service.ExpireReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalUserBalanceService;
import com.netease.snailreader.service.readtime.impl.business.service.OutTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.PayInspireService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGrantService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.UserService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.OutTradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.OutTradeType;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeGainWay;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeType;
import com.netease.snailreader.service.readtime.impl.constant.UserBalanceGainWay;
import com.netease.snailreader.service.readtime.impl.entity.ExpireReadTime;
import com.netease.snailreader.service.readtime.impl.entity.OutTrade;
import com.netease.snailreader.service.readtime.impl.entity.PayInspire;
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeGrant;
import com.netease.snailreader.service.readtime.impl.entity.User;
import com.netease.snailreader.service.readtime.impl.entity.trade.ReadTimeTrade;

/**
 * @author baizhichao
 */
@org.apache.dubbo.config.annotation.Service
public class ReadTimeServiceImpl implements ReadTimeService {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(getClass());

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private LocalReadTimeService localReadTimeService;

    @Autowired
    private ExpireReadTimeService expireReadTimeService;

    @Autowired
    private ReadTimeGrantService readTimeGrantService;

    @Autowired
    private ReadDataAdapter readDataAdapter;

    @Autowired
    private ReadTimeFacade readTimeFacade;

    @Autowired
    private UserService userService;

    @Autowired
    @Qualifier("redisKvService")
    private KvService kvService;

    @Autowired
    private YunXinService yunXinService;

    @Autowired
    private Delegate delegate;

    @Override
    public void addCountDownReadTime(long userId, int gainTimes, int gainWay, long nowTime, String relatedId,
                                     String platform, String deviceId, long startTime,
                                     long endTime) throws ReadTimeServiceException {
        ReadTime readTime = ReadTime
                .newInstance(userId, platform, deviceId, nowTime, gainWay, ReadTimeType.COUNT_DOWN, relatedId,
                             gainTimes, startTime, endTime);
        localReadTimeService.addReadTime(readTime);
    }

    @Override
    public void addDeadLineReadTime(long userId, int days, int gainWay, long nowTime, String relatedId, String platform,
                                    String deviceId) throws ReadTimeServiceException {
        readTimeFacade.addDeadLineReadTime(userId, days, gainWay, nowTime, relatedId, platform, deviceId);
    }

    @Override
    @Deprecated
    public void grantDeadLineReadTime(final Collection<Long> userIds, final int days, final String operator,
                                      final String remark) throws ReadTimeServiceException {
        transactionSupport.doWithTransaction(() -> {
            for (long userId : userIds) {
                doGrantDeadLineReadTime(0, userId, days, operator, remark, null);
            }
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grantDeadLineReadTime(long taskId, long userId, int days, String operator, String remark,
                                      String message) throws ReadTimeServiceException {
        String lockKey = keyMaker.make("grantDeadLineReadTime", userId + "#" + taskId);
        if (!kvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.error("error get lockKey for task : {}, userId : {}", taskId, userId);
            return;
        }
        try {
            //查询此任务用户是否已经操作过
            SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andEquals("taskId", taskId);
            if (readTimeGrantService.count(sqlQuery) > 0) {
                return;
            }
            doGrantDeadLineReadTime(taskId, userId, days, operator, remark, message);
        } finally {
            kvService.remove(lockKey);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grantCountDownReadTime(long taskId, long userId, int seconds, String operator, String remark,
                                       String message) {
        String lockKey = keyMaker.make("grantCountDownReadTime", userId + "#" + taskId);
        if (!kvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.error("error get lockKey for task : {}, userId : {}", taskId, userId);
            return;
        }
        try {
            //查询此任务用户是否已经操作过
            SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andEquals("taskId", taskId);
            if (readTimeGrantService.count(sqlQuery) > 0) {
                return;
            }
            long nowTime = System.currentTimeMillis();
            ReadTimeGrant grant = new ReadTimeGrant();
            grant.setUserId(userId);
            grant.setOperator(operator);
            grant.setRemark(remark);
            grant.setCreateTime(nowTime);
            grant.setTaskId(taskId);
            grant.setType(ReadTimeType.COUNT_DOWN.getIntValue());
            readTimeGrantService.addGrant(grant);
            addCountDownReadTime(userId, seconds, ReadTimeGainWay.AWARD.getIntValue(), nowTime,
                                 String.valueOf(grant.getId()), ClientPlatform.CLIENT.getStringValue(), null,
                                 DateTime.now().withMillisOfDay(0).getMillis(),
                                 DateTime.now().plusDays(1).withMillisOfDay(0).getMillis());
            if (StringUtils.isNotBlank(message)) {
                try {
                    User user = userService.getUser(userId);
                    if (user == null) {
                        logger.error("error find user for task : {} , userId : {}", taskId, userId);
                        return;
                    }
                    yunXinService.sendMessage(CommonConfig.UserId.UUID_WXN, user.getUuid(), message);
                } catch (IOException e) {
                    logger.error("error send message for task : {}, user : {}", taskId, userId);
                }
            }
        } finally {
            kvService.remove(lockKey);
        }
    }

    private void doGrantDeadLineReadTime(long taskId, long userId, int days, String operator, String remark,
                                         String message) {
        long nowTime = System.currentTimeMillis();
        int gainWay = ReadTimeGainWay.AWARD.getIntValue();
        String platform = ClientPlatform.CLIENT.getStringValue();

        ReadTimeGrant grant = new ReadTimeGrant();
        grant.setUserId(userId);
        grant.setOperator(operator);
        grant.setRemark(remark);
        grant.setCreateTime(nowTime);
        grant.setTaskId(taskId);
        grant.setType(ReadTimeType.DEAD_LINE.getIntValue());
        readTimeGrantService.addGrant(grant);

        String relatedId = String.valueOf(grant.getId());
        if (days > 0) {
            readTimeFacade.addDeadLineReadTime(userId, days, gainWay, nowTime, relatedId, platform, null);
        } else {
            ExpireReadTime expireReadTime = expireReadTimeService.getExpireReadTime(userId, true);
            if (expireReadTime == null) {
                logger.warn("can not find expireReadTime for user, task : {}, userId : {}", taskId, userId);
                return;
            }
            long startTime = expireReadTime.getExpireTime();
            long endTime = startTime + days * DateUtils.MILLIS_PER_DAY;
            if (endTime < 0) {
                logger.warn("error take back readTime day count, task : {}, userId : {}", taskId, userId);
                return;
            }
            readTimeFacade.takeBackDeadLineReadTime(userId, -days, gainWay, nowTime, relatedId, platform, null);
        }
        if (StringUtils.isNotBlank(message)) {
            try {
                User user = userService.getUser(userId);
                if (user == null) {
                    logger.error("error find user for task : {} , userId : {}", taskId, userId);
                    return;
                }
                message = message.replace("###day###", String.valueOf(days));
                yunXinService.sendMessage(CommonConfig.UserId.UUID_WXN, user.getUuid(), message);
            } catch (IOException e) {
                logger.error("error send message for task : {}, user : {}", taskId, userId);
            }
        }
    }

    @Override
    public int getCountDownReadTime(long userId, long nowTime) throws ReadTimeServiceException {
        return localReadTimeService.getCountDownReadTimes(userId, nowTime);
    }

    @Override
    public long getDeadLineReadTime(long userId) throws ReadTimeServiceException {
        return expireReadTimeService.getExpireTime(userId, true);
    }

    @Override
    public Map<Long, Long> getDeadLineReadTime(Collection<Long> userIds) throws ReadTimeServiceException {
        return expireReadTimeService.getExpireTimes(userIds);
    }

    @Override
    public int getLeftDayReadTimes(long userId, long nowTime) throws ReadTimeServiceException {
        return readDataAdapter.getLeftDayReadTimes(userId, nowTime);
    }

    @Override
    public int getDayReadWords(long userId, long nowTime) throws ReadTimeServiceException {
        return readDataAdapter.getDayReadWords(userId, nowTime);
    }

    @Override
    public int getDayReadTimes(long userId, long nowTime) throws ReadTimeServiceException {
        return readDataAdapter.getDayReadTimes(userId, nowTime);
    }

    @Override
    public int getTotalReadTimes(long userId) throws ReadTimeServiceException {
        return readDataAdapter.getTotalReadTimes(userId);
    }

    @Override
    public int getTotalLegacyReadTimes(long userId) throws ReadTimeServiceException {
        return readDataAdapter.getTotalLegacyReadTimes(userId);
    }

    @Override
    public int getTotalReadTimesWithLegacy(long userId) throws ReadTimeServiceException {
        return readDataAdapter.getTotalReadTimesWithLegacy(userId);
    }

    @Override
    public void copyLegacyReadTimes(long fromUserId, long toUserId) throws ReadTimeServiceException {
        readDataAdapter.copyLegacyReadTimes(fromUserId, toUserId);
    }

    @Override
    public void transferExpireReadTimes(long fromUserId, long toUserId) throws ReadTimeServiceException {
        readTimeFacade.transferExpireReadTimes(fromUserId, toUserId);
    }

    @Override
    public void buy(long userId, ReadTimeGood good, String platform, String deviceId, boolean isUnlock,
                    boolean autoBuy) throws ReadTimeServiceException {
        BuyReadTimeRequest request = new BuyReadTimeRequest();
        request.setUserId(userId);
        request.setGood(good);
        request.setPlatform(platform);
        request.setDeviceId(deviceId);
        request.setUnlock(isUnlock);
        request.setAutoBuy(autoBuy);
        buy(request);
    }

    @Override
    public String buy(BuyReadTimeRequest request) throws ReadTimeServiceException {
        ReadTimeGainWay readTimeGainWay = ReadTimeGainWay.BALANCE_BUY;
        UserBalanceGainWay balanceGainWay = UserBalanceGainWay.BUY_READ_TIME;
        if (request.isUnlock()) {
            readTimeGainWay = request.isAutoBuy() ? ReadTimeGainWay.AUTO_UNLOCK_BUY : ReadTimeGainWay.UNLOCK_BUY;
            balanceGainWay = request.isAutoBuy() ? UserBalanceGainWay.AUTO_UNLOCK_READ_TIME
                                                 : UserBalanceGainWay.UNLOCK_READ_TIME;
        }
        Map<String, Object> map = delegate
                .buyReadTime(request.getUserId(), request.getGood(), request.getPlatform(), request.getDeviceId(),
                             readTimeGainWay, balanceGainWay, request.getGiftToken());
        return (String) map.get("relatedId");
    }

    @SuppressWarnings("deprecation")
    @Override
    public void outBuy(String partnerId, String outTradeNo, long userId, int money, int amount, int days, long goodId,
                       long payTime) {
        ReadTimeGainWay gainWay = ReadTimeGainWay.OUT_BUY;
        delegate.outBuyReadTime(partnerId, outTradeNo, userId, money, amount, days, goodId, payTime, gainWay);
    }

    @Override
    public void outBuy(OutBuyRequest request) {
        delegate.outBuy(request);
    }

    @Override
    public int outBuyPostpone(long userId, String mobile) {
        return delegate.outBuyPostpone(userId, mobile);
    }

    @Service
    static class Delegate {

        @Autowired
        private ReadTimeFacade readTimeFacade;

        @Autowired
        private LocalUserBalanceService localUserBalanceService;

        @Autowired
        private ReadTimeTradeService readTimeTradeService;

        @Autowired
        private OutTradeService outTradeService;

        @Autowired
        private PayInspireService payInspireService;

        @Autowired
        private ReadTimeGoodService readTimeGoodService;

        @SuppressWarnings("deprecation")
        @Transactional(rollbackFor = Exception.class)
        @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE, routingKey = "readtime.buy", body = "#returnValue")
        public Map<String, Object> buyReadTime(long userId, ReadTimeGood good, String platform, String deviceId,
                                               ReadTimeGainWay readTimeGainWay, UserBalanceGainWay balanceGainWay,
                                               String inspireToken) {
            String relatedId = UUID.randomUUID().toString() + "#" + good.getGoodId();
            int days = good.getDays();
            int gainMoney = -good.getMoney();
            int gainWay = balanceGainWay.getIntValue();
            String description = balanceGainWay.getDescription();
            if (balanceGainWay == UserBalanceGainWay.BUY_READ_TIME) {
                description = String.format("购买%s天时长", days);
            }
            localUserBalanceService
                    .addUserBalance(userId, gainMoney, gainWay, relatedId, description, platform, deviceId,
                                    good.getGoodId());

            long time = System.currentTimeMillis();
            PayMethod payMethod = PayMethod.APP_BALANCE;
            ReadTimeTrade trade = ReadTimeTrade.newInstance(userId, good, payMethod, platform, deviceId, null, null);
            trade.setRelatedId(relatedId);
            readTimeTradeService.addReadTimeTrade(trade);
            readTimeTradeService.updateReadTimeTradeAsPaid(trade.getTradeId(), time);
            readTimeFacade.addDeadLineReadTime(userId, days, readTimeGainWay.getIntValue(), time, relatedId, platform,
                                               deviceId);

            //支付激励
            if (StringUtils.isNotBlank(inspireToken)) {
                PayInspire payInspire = payInspireService.getInspire(userId, inspireToken);
                if (payInspire != null && !payInspire.isUsed()) {
                    if (good.getDays() == readTimeGoodService.getGood(payInspire.getGoodId()).getDays()) {
                        payInspireService.useInspire(userId, inspireToken, trade.getTradeNo(), payInspire);
                    }
                }
            }

            Map<String, Object> map = new HashMap<>();
            map.put("userId", userId);
            map.put("relatedId", relatedId);
            return map;
        }

        @Deprecated
        @Transactional(rollbackFor = Exception.class)
        public void outBuyReadTime(String partnerId, String outTradeNo, long userId, int money, int amount, int days,
                                   long goodId, long payTime, ReadTimeGainWay readTimeGainWay) {
            PayMethod payMethod = PayMethod.APP_OUT;
            String clientPlatform = ClientPlatform.CLIENT.getStringValue();
            ReadTimeTrade trade = ReadTimeTrade
                    .newPaidInstance(userId, goodId, amount, days, money, payTime, payMethod, clientPlatform, null);
            readTimeTradeService.addReadTimeTrade(trade);
            OutTrade outTrade = OutTrade.newPaidInstance(trade, partnerId, outTradeNo);
            outTradeService.addOutTrade(outTrade);
            readTimeFacade.addDeadLineReadTime(userId, days, readTimeGainWay.getIntValue(), payTime, trade.getTradeNo(),
                                               clientPlatform, null);
        }

        @Transactional(rollbackFor = Exception.class)
        public void outBuy(OutBuyRequest request) {
            // 当前只支持时长购买
            ReadTimeGainWay gainWay;
            if (request.getTradeType() == OutTradeType.READ_TIME_PAY.getIntValue()) {
                gainWay = ReadTimeGainWay.OUT_BUY;
            } else if (request.getTradeType() == OutTradeType.READ_TIME_PRESENT.getIntValue()) {
                gainWay = ReadTimeGainWay.OUT_PRESENT;
            } else {
                return;
            }
            // 判断订单状态，如果是延迟到账，则不写入时长数据，等条件触发时再写入
            String clientPlatform = ClientPlatform.CLIENT.getStringValue();
            ReadTimeTrade trade = ReadTimeTrade.newPaidInstance(request, PayMethod.APP_OUT, clientPlatform, null);
            OutTrade outTrade = OutTrade.newInstance(request, trade);
            if (request.getTradeStatus() == OutTradeStatus.COMPLETE.getIntValue()) {
                if (request.getUserId() <= 0) {
                    throw new IllegalArgumentException("userId <= 0");
                }

                readTimeTradeService.addReadTimeTrade(trade);
                outTradeService.addOutTrade(outTrade);
                readTimeFacade.addDeadLineReadTime(request.getUserId(), request.getDays(), gainWay.getIntValue(),
                                                   System.currentTimeMillis(), trade.getTradeNo(), clientPlatform,
                                                   null);
            } else if (request.getTradeStatus() == OutTradeStatus.POSTPONE.getIntValue()) {
                outTradeService.addOutTrade(outTrade);
            }
        }

        @Transactional
        public int outBuyPostpone(long userId, String mobile) {
            if (userId <= 0 || !StringUtils.isNumeric(mobile)) {
                return 0;
            }
            long time = System.currentTimeMillis();
            long minCreateTime = time - Duration.ofDays(180).toMillis();
            SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", 0).andEquals("relatedId", mobile)
                                              .andGreaterThanEquals("createTime", minCreateTime)
                                              .andEquals("tradeStatus", OutTradeStatus.POSTPONE.getIntValue());
            List<OutTrade> outTrades = outTradeService.selectList(sqlQuery);
            if (outTrades.isEmpty()) {
                return 0;
            }
            int totalDays = 0;
            for (OutTrade outTrade : outTrades) {
                ReadTimeGainWay gainWay;
                if (outTrade.getTradeType() == OutTradeType.READ_TIME_PAY.getIntValue()) {
                    gainWay = ReadTimeGainWay.OUT_BUY;
                } else if (outTrade.getTradeType() == OutTradeType.READ_TIME_PRESENT.getIntValue()) {
                    gainWay = ReadTimeGainWay.OUT_PRESENT;
                } else {
                    throw new IllegalStateException("unknown out trade type: " + outTrade.getTradeType());
                }
                outTrade.setUserId(userId);
                outTrade.setTradeStatus(OutTradeStatus.COMPLETE.getIntValue());
                outTrade.setPayTime(time);
                String clientPlatform = ClientPlatform.CLIENT.getStringValue();
                ReadTimeTrade trade = ReadTimeTrade.newPaidInstance(outTrade, PayMethod.APP_OUT, clientPlatform);
                totalDays += trade.getDays();
                outTradeService.updatePostpone(outTrade);
                readTimeTradeService.addReadTimeTrade(trade);
                readTimeFacade
                        .addDeadLineReadTime(userId, trade.getDays(), gainWay.getIntValue(), System.currentTimeMillis(),
                                             trade.getTradeNo(), clientPlatform, null);
            }
            return totalDays;
        }
    }
}
