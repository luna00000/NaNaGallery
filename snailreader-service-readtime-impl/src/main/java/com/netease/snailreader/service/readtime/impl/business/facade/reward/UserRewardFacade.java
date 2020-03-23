package com.netease.snailreader.service.readtime.impl.business.facade.reward;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.common.util.BeanUtil;
import com.netease.snailreader.common.util.CollectionUtil;
import com.netease.snailreader.service.account.api.AccountService;
import com.netease.snailreader.service.common.api.YunXinService;
import com.netease.snailreader.service.readtime.api.entity.reward.RewardRequest;
import com.netease.snailreader.service.readtime.impl.PaySupport;
import com.netease.snailreader.service.readtime.impl.business.service.UserService;
import com.netease.snailreader.service.readtime.impl.business.service.reward.LocalUserRewardService;
import com.netease.snailreader.service.readtime.impl.business.service.reward.UserCheatOperateLogService;
import com.netease.snailreader.service.readtime.impl.business.service.reward.UserCheatRecordService;
import com.netease.snailreader.service.readtime.impl.business.service.reward.UserRewardCashOutTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.reward.UserRewardRecordService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.reward.CashOutStatus;
import com.netease.snailreader.service.readtime.impl.constant.reward.CheatOperateStatus;
import com.netease.snailreader.service.readtime.impl.constant.reward.CheatRecordStatus;
import com.netease.snailreader.service.readtime.impl.constant.reward.IdentityStatus;
import com.netease.snailreader.service.readtime.impl.constant.reward.UserRewardGainWay;
import com.netease.snailreader.service.readtime.impl.constant.reward.UserRewardRecordStatus;
import com.netease.snailreader.service.readtime.impl.entity.User;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserCheatRecord;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardCashOutTrade;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardRecord;
import com.netease.snailreader.service.readtime.impl.helper.pay.PayHelper;

@Service
public class UserRewardFacade extends PaySupport {

    private static final KeyMaker keymaker = KeyMakerFactory.getKeyMaker(UserRewardFacade.class);

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private UserRewardRecordService userRewardRecordService;

    @Autowired
    private LocalUserRewardService localUserRewardService;

    @Autowired
    @Qualifier("unionKvService")
    private KvService kvService;

    @Autowired
    private UserRewardCashOutTradeService userRewardCashOutTradeService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private YunXinService yunXinService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserCheatRecordService userCheatRecordService;

    @Autowired
    private UserCheatOperateLogService userCheatOperateLogService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Transactional(rollbackFor = Exception.class)
    public boolean addShareReadReward(RewardRequest rewardRequest) {
        //根据参与共读付款记录控制并发
        String lockKey = keymaker.make("addShareReadReward", rewardRequest.getRelatedId());
        if (!kvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.error("get addShareReadReward lock error for userBalanceRecord : {}", rewardRequest.getRelatedId());
            return false;
        }
        try {
            SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", rewardRequest.getUserId())
                                              .andEquals("sourceType", rewardRequest.getSourceType())
                                              .andEquals("sourceId", rewardRequest.getSourceId())
                                              .andEquals("relatedId", rewardRequest.getRelatedId());
            if (userRewardRecordService.count(sqlQuery) > 0) {
                return false;
            }
            UserRewardRecord rewardRecord = new UserRewardRecord();
            BeanUtil.copyProperties(rewardRecord, rewardRequest);
            userRewardRecordService.insert(rewardRecord);
            localUserRewardService.addRewardBalance(rewardRequest.getUserId(), rewardRequest.getGainMoney(),
                                                    UserRewardGainWay.SHARE_READ_REWARD,
                                                    String.valueOf(rewardRecord.getId()));
            return true;
        } finally {
            kvService.remove(lockKey);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean addRewards(List<RewardRequest> requests) {
        final Set<Long> rewardRecordIds = new HashSet<>();
        for (RewardRequest request : requests) {
            UserRewardGainWay gainWay = UserRewardGainWay.parse(request.getGainWay());
            if (gainWay == null) {
                throw new IllegalStateException("gainWay needed");
            }
            SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", request.getUserId())
                                              .andEquals("sourceType", request.getSourceType())
                                              .andEquals("sourceId", request.getSourceId())
                                              .andEquals("relatedId", request.getRelatedId());
            if (userRewardRecordService.count(sqlQuery) > 0) {
                return false;
            }
            UserRewardRecord rewardRecord = new UserRewardRecord();
            BeanUtil.copyProperties(rewardRecord, request);
            userRewardRecordService.insert(rewardRecord);
            localUserRewardService.addRewardBalance(request.getUserId(), request.getGainMoney(), gainWay,
                                                    String.valueOf(rewardRecord.getId()));
            rewardRecordIds.add(rewardRecord.getId());
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
            @Override
            public void afterCommit() {
                rabbitTemplate.convertAndSend(CommonConfig.MQ.DEFAULT_EXCHANGE, "rewards.added", rewardRecordIds);
            }
        });
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean addBookReward(long userId, int dayTime) {
        String lockKey = keymaker.make("addBookReward", userId + "#" + dayTime);
        if (!kvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.error("get addBookReward lock error for user : {}, dayTime : {}", userId, dayTime);
            return false;
        }
        try {
            return doBookReward(userId, dayTime, UserRewardRecordStatus.PENDING, UserRewardGainWay.BOOK_REWARD);
        } finally {
            kvService.remove(lockKey);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean passCheat(long id, String operator, String remark) {
        String lockKey = keymaker.make("passCheat", id);
        if (!kvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.error("get passCheat lock error for id : {}", id);
            return false;
        }
        try {
            UserCheatRecord record = userCheatRecordService.getById(id);
            if (record == null) {
                return false;
            }
            if (record.getStatus() != CheatRecordStatus.PENDING) {
                return false;
            }
            record.setOperator(operator);
            record.setRemark(remark);
            record.setStatus(CheatRecordStatus.PASS);
            userCheatRecordService.update(record);
            userCheatOperateLogService.insert(id, operator, remark, null, CheatOperateStatus.PASS);
            return doBookReward(record.getUserId(), record.getDayTime(), UserRewardRecordStatus.VIOLATION,
                                UserRewardGainWay.PASS_CHEAT);
        } finally {
            kvService.remove(lockKey);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void clearCheat(long id, String operator, String remark) {
        UserCheatRecord record = userCheatRecordService.getById(id);
        if (record == null) {
            return;
        }
        if (record.getStatus() != CheatRecordStatus.PENDING) {
            return;
        }
        record.setOperator(operator);
        record.setRemark(remark);
        record.setStatus(CheatRecordStatus.CLEAR);
        userCheatRecordService.update(record);
        SqlUpdate sqlUpdate = new SqlUpdate().whereEquals("userId", record.getUserId())
                                             .andEquals("dayTime", record.getDayTime())
                                             .andEquals("status", UserRewardRecordStatus.VIOLATION)
                                             .setLiteral("status", UserRewardRecordStatus.INVALID);
        userRewardRecordService.update(sqlUpdate, null);
        userCheatOperateLogService.insert(id, operator, remark, null, CheatOperateStatus.CLEAR);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean revertCheat(long id, String operator, String remark, String message) throws IOException {
        String lockKey = keymaker.make("revertCheat", id);
        if (!kvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.error("get revertCheat lock error for id : {}", id);
            return false;
        }
        try {
            UserCheatRecord record = userCheatRecordService.getById(id);
            if (record == null) {
                return false;
            }
            if (record.getStatus() != CheatRecordStatus.CLEAR) {
                return false;
            }
            record.setOperator(operator);
            record.setRemark(remark);
            record.setStatus(CheatRecordStatus.PASS);
            userCheatRecordService.update(record);
            userCheatOperateLogService.insert(id, operator, remark, message, CheatOperateStatus.PASS);
            doBookReward(record.getUserId(), record.getDayTime(), UserRewardRecordStatus.INVALID,
                         UserRewardGainWay.REVERT_CHEAT);
            sendMessage(record.getUserId(), message);
            return true;
        } finally {
            kvService.remove(lockKey);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void keepCheat(long id, String operator, String remark, String message) throws IOException {
        UserCheatRecord record = userCheatRecordService.getById(id);
        if (record == null) {
            return;
        }
        if (record.getStatus() != CheatRecordStatus.CLEAR) {
            return;
        }
        record.setOperator(operator);
        record.setRemark(remark);
        userCheatRecordService.update(record);
        userCheatOperateLogService.insert(id, operator, remark, message, CheatOperateStatus.KEEP);
        sendMessage(record.getUserId(), message);
    }

    private boolean doBookReward(long userId, int dayTime, UserRewardRecordStatus fromStatus,
                                 UserRewardGainWay gainWay) {
        if (fromStatus == UserRewardRecordStatus.VALID) {
            return false;
        }
        SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andEquals("dayTime", dayTime)
                                          .andEquals("status", fromStatus);
        List<UserRewardRecord> recordList = userRewardRecordService.selectListNoLimit(sqlQuery);
        if (CollectionUtils.isEmpty(recordList)) {
            return false;
        }
        Set<Long> ids = recordList.stream().map(UserRewardRecord::getId).collect(Collectors.toSet());
        int updateCount = 0;
        for (List<Long> splitIds : CollectionUtil.splitCollection(ids, 1000)) {
            SqlUpdate sqlUpdate = new SqlUpdate().whereIn("id", splitIds).andEquals("status", fromStatus)
                                                 .setLiteral("status", UserRewardRecordStatus.VALID);
            updateCount += userRewardRecordService.update(sqlUpdate, null);
        }
        if (updateCount != recordList.size()) {
            throw new IllegalStateException("update error count for doBookReward");
        }
        int gainMoney = recordList.stream().mapToInt(UserRewardRecord::getGainMoney).sum();
        localUserRewardService.addRewardBalance(userId, gainMoney, gainWay, StringUtils.join(ids, ","));
        return true;
    }

    public boolean passCashOut(long id, String realName, String operator) {
        String lockKey = keymaker.make("passCashOut", id);
        if (!kvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.error("get passCashOut lock error for id : {}", id);
            return false;
        }
        try {
            UserRewardCashOutTrade trade = userRewardCashOutTradeService.getById(id);
            if (trade == null) {
                return false;
            }
            if (trade.getStatus() != CashOutStatus.PENDING) {
                return false;
            }
            if (localUserRewardService.getBalance(trade.getUserId(), false) -
                userRewardCashOutTradeService.pendingMoney(trade.getUserId()) < 0) {
                throw new IllegalStateException("lack balance for cash out");
            }
            PayMethod payMethod = PayMethod.parse(trade.getPayMethod());
            if (payMethod == null) {
                throw new IllegalStateException("payMethod not found");
            }
            PayHelper payHelper = getPayHelper(payMethod);
            return payHelper.remit(trade, payMethod, realName, operator);
        } finally {
            kvService.remove(lockKey);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void cashOutSuccess(long id, String operator, String appId, long payTime, String paymentNo) {
        String lockKey = keymaker.make("cashOutSuccess", id);
        if (!kvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.error("get cashOutSuccess lock error for id : {}", id);
            return;
        }
        try {
            UserRewardCashOutTrade trade = userRewardCashOutTradeService.getById(id);
            if (trade == null) {
                return;
            }
            if (trade.getStatus() != CashOutStatus.PENDING) {
                return;
            }
            trade.setAppId(appId);
            trade.setPaymentNo(paymentNo);
            trade.setPayTime(payTime);
            trade.setTradeStatus(TradeStatus.PAID);
            trade.setStatus(CashOutStatus.PASS);
            trade.setOperator(operator);
            userRewardCashOutTradeService.updateCacheOut(trade);
            localUserRewardService.addRewardBalance(trade.getUserId(), -trade.getMoney(), UserRewardGainWay.CASH_OUT,
                                                    String.valueOf(id));
            accountService.updateIdentityStatus(trade.getUserId(), IdentityStatus.Pass.getIntValue());
        } finally {
            kvService.remove(lockKey);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void settleCashOut(long cashOutId, String operator) {
        String lockKey = keymaker.make("settleCashOut", cashOutId);
        if (!kvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.error("get settleCashOut lock error for id : {}", cashOutId);
            return;
        }
        try {
            UserRewardCashOutTrade trade = userRewardCashOutTradeService.getById(cashOutId);
            if (trade == null) {
                return;
            }
            if (trade.getStatus() != CashOutStatus.PENDING) {
                return;
            }
            trade.setPayTime(System.currentTimeMillis());
            trade.setTradeStatus(TradeStatus.PAID);
            trade.setStatus(CashOutStatus.PASS);
            trade.setOperator(operator);
            userRewardCashOutTradeService.updateCacheOut(trade);
            localUserRewardService.addRewardBalance(trade.getUserId(), -trade.getMoney(), UserRewardGainWay.CASH_OUT,
                                                    String.valueOf(cashOutId));
        } finally {
            kvService.remove(lockKey);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean rejectCashOut(long cashOutId, String operator, String remark, String message) throws IOException {
        String lockKey = keymaker.make("rejectCashOut", cashOutId);
        if (!kvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.error("get rejectCashOut lock error for id : {}", cashOutId);
            return false;
        }
        try {
            UserRewardCashOutTrade trade = userRewardCashOutTradeService.getById(cashOutId);
            if (trade == null) {
                return false;
            }
            if (trade.getStatus() != CashOutStatus.PENDING) {
                return false;
            }
            trade.setStatus(CashOutStatus.DENY);
            trade.setOperator(operator);
            trade.setRemark(remark);
            userRewardCashOutTradeService.updateCacheOut(trade);
            sendMessage(trade.getUserId(), message);
            return true;
        } finally {
            kvService.remove(lockKey);
        }
    }

    private void sendMessage(long userId, String message) throws IOException {
        if (StringUtils.isBlank(message)) {
            return;
        }
        User user = userService.getUser(userId);
        yunXinService.sendMessage(CommonConfig.UserId.UUID_WXN, user.getUuid(), message);
    }
}
