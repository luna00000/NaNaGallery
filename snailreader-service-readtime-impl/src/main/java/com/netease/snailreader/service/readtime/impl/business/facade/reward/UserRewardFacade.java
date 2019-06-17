package com.netease.snailreader.service.readtime.impl.business.facade.reward;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.common.util.BeanUtil;
import com.netease.snailreader.service.account.api.AccountService;
import com.netease.snailreader.service.readtime.api.entity.reward.RewardRequest;
import com.netease.snailreader.service.readtime.impl.PaySupport;
import com.netease.snailreader.service.readtime.impl.business.service.reward.LocalUserRewardService;
import com.netease.snailreader.service.readtime.impl.business.service.reward.UserRewardCashOutTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.reward.UserRewardRecordService;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.reward.CashOutStatus;
import com.netease.snailreader.service.readtime.impl.constant.reward.IdentityStatus;
import com.netease.snailreader.service.readtime.impl.constant.reward.UserRewardGainWay;
import com.netease.snailreader.service.readtime.impl.constant.reward.UserRewardRecordStatus;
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
    private NkvService nkvService;

    @Autowired
    private UserRewardCashOutTradeService userRewardCashOutTradeService;

    @Autowired
    private AccountService accountService;

    @Transactional(rollbackFor = Exception.class)
    public boolean addShareReadReward(RewardRequest rewardRequest) {
        //根据参与共读付款记录控制并发
        String lockKey = keymaker.make("addShareReadReward", rewardRequest.getRelatedId());
        if (!nkvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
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
            nkvService.remove(lockKey);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean addBookReward(long userId, int dayTime) {
        String lockKey = keymaker.make("addBookReward", userId + "#" + dayTime);
        if (!nkvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
            logger.error("get addBookReward lock error for user : {}, dayTime : {}", userId, dayTime);
            return false;
        }
        try {
            SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andEquals("dayTime", dayTime)
                                              .andEquals("status", UserRewardRecordStatus.PENDING);
            List<UserRewardRecord> recordList = userRewardRecordService.selectListNoLimit(sqlQuery);
            if (CollectionUtils.isEmpty(recordList)) {
                return false;
            }
            Set<Long> ids = recordList.stream().map(UserRewardRecord::getId).collect(Collectors.toSet());
            SqlUpdate sqlUpdate = new SqlUpdate().whereIn("id", ids, true)
                                                 .andEquals("status", UserRewardRecordStatus.PENDING)
                                                 .setLiteral("status", UserRewardRecordStatus.VALID);
            if (userRewardRecordService.update(sqlUpdate, null) != recordList.size()) {
                throw new IllegalStateException("update error count for addBookReward");
            }
            int gainMoney = recordList.stream().mapToInt(UserRewardRecord::getGainMoney).sum();
            localUserRewardService
                    .addRewardBalance(userId, gainMoney, UserRewardGainWay.BOOK_REWARD, StringUtils.join(ids, ","));
            return true;
        } finally {
            nkvService.remove(lockKey);
        }
    }

    public boolean passCashOut(long id, String realName, String operator) {
        String lockKey = keymaker.make("passCashOut", id);
        if (!nkvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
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
            if (localUserRewardService.getBalance(trade.getUserId(), false) - trade.getMoney() < 0) {
                throw new IllegalStateException("lack balance for cash out");
            }
            PayMethod payMethod = PayMethod.parse(trade.getPayMethod());
            if (payMethod == null) {
                throw new IllegalStateException("payMethod not found");
            }
            PayHelper payHelper = getPayHelper(payMethod);
            return payHelper.remit(trade, payMethod, realName, operator);
        } finally {
            nkvService.remove(lockKey);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void cashOutSuccess(long id, String operator, String appId, long payTime, String paymentNo) {
        String lockKey = keymaker.make("cashOutSuccess", id);
        if (!nkvService.getLock(lockKey, DateConstants.SECONDS_PER_MINUTE)) {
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
            nkvService.remove(lockKey);
        }
    }
}
