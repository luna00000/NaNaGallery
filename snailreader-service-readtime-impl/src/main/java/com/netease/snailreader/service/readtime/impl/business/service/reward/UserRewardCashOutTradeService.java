package com.netease.snailreader.service.readtime.impl.business.service.reward;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.cache.annotation.SingleCache;
import com.netease.snailreader.common.component.cache.annotation.SingleInvalidCache;
import com.netease.snailreader.common.component.cache.annotation.SingleInvalidCaches;
import com.netease.snailreader.common.component.concurrent.annotation.SyncOption;
import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.reward.CashOutStatus;
import com.netease.snailreader.service.readtime.impl.dao.mapper.reward.UserRewardCashOutTradeMapper;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardCashOutTrade;
import com.netease.snailreader.service.readtime.impl.entity.trade.TradeType;
import com.netease.snailreader.service.readtime.impl.util.TradeUtil;

@Service
public class UserRewardCashOutTradeService {

    private static final String pendingMoney = "pendingMoney";

    private static final String cashOutMoney = "cashOutMoney";

    private static final SqlInsert SQL_INSERT = new SqlInsert()
            .mappingAllFields(UserRewardCashOutTrade.class, "id", "createTime").mappingLiteral("id", "seq")
            .mappingLiteral("createTime", "UNIX_TIMESTAMP()*1000")
            .mappingLiteral("updateTime", "UNIX_TIMESTAMP()*1000");

    @Autowired
    private UserRewardCashOutTradeMapper userRewardCashOutTradeMapper;

    public UserRewardCashOutTrade getById(long id) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("id", id);
        return userRewardCashOutTradeMapper.selectOne(sqlQuery);
    }

    @SingleCache(namespace = pendingMoney,
                 key = "#userId",
                 expireSeconds = DateConstants.SECONDS_FIVE_MINUTES,
                 syncOption = @SyncOption)
    public int pendingMoney(long userId) {
        SqlQuery sqlQuery = new SqlQuery().columns("sum(money) as money").whereEquals("userId", userId)
                                          .andEquals("status", CashOutStatus.PENDING);
        UserRewardCashOutTrade trade = userRewardCashOutTradeMapper.partiallySelectOne(sqlQuery);
        return trade == null ? 0 : trade.getMoney();
    }

    @SingleCache(namespace = cashOutMoney, key = "#userId", expireSeconds = DateConstants.SECONDS_PER_MINUTE)
    public int cashOutMoney(long userId) {
        SqlQuery sqlQuery = new SqlQuery().columns("sum(money) as money").whereEquals("userId", userId)
                                          .andEquals("status", CashOutStatus.PASS);
        UserRewardCashOutTrade trade = userRewardCashOutTradeMapper.partiallySelectOne(sqlQuery);
        return trade == null ? 0 : trade.getMoney();
    }

    @SingleInvalidCache(namespace = pendingMoney, key = "#trade.userId", syncOption = @SyncOption)
    public void insert(UserRewardCashOutTrade trade) {
        trade.setTradeStatus(TradeStatus.UNPAID);
        trade.setStatus(CashOutStatus.PENDING);
        trade.setTradeNo(TradeUtil.genTradeNo(trade.getUserId(), System.currentTimeMillis(), TradeType.CASH_OUT));
        userRewardCashOutTradeMapper.insertOne(SQL_INSERT, trade);
    }

    @SingleInvalidCaches(singles = {
            @SingleInvalidCache(namespace = pendingMoney, key = "#trade.userId", syncOption = @SyncOption),
            @SingleInvalidCache(namespace = cashOutMoney, key = "#trade.userId") })
    public void updateCacheOut(UserRewardCashOutTrade trade) {//后台通过或驳回
        SqlUpdate sqlUpdate = new SqlUpdate()
                .setFields("tradeStatus", "appId", "payTime", "operator", "remark", "status", "paymentNo")
                .setLiteral("updateTime", "UNIX_TIMESTAMP()*1000").whereEquals("id", trade.getId());
        userRewardCashOutTradeMapper.update(sqlUpdate, trade);
    }
}
