package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.message.SendMessage;
import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.dao.mapper.CommonTradeMapper;
import com.netease.snailreader.service.readtime.impl.entity.trade.CommonTrade;

/**
 * @author xuqiang
 * @since 2019-07-11
 */
@Service
public class CommonTradeService {

    @Autowired
    private CommonTradeMapper commonTradeMapper;

    private static final SqlInsert SQL_INSERT = new SqlInsert().mappingAllFields(CommonTrade.class, "id")
                                                               .mappingLiteral("id", "seq");

    public void add(CommonTrade trade) {
        int count = commonTradeMapper.insertOne(SQL_INSERT, trade);
        if (count != 1) {
            throw new IllegalStateException("add common trade failed");
        }
    }

    public CommonTrade getTrade(String tradeNo) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("tradeNo", tradeNo);
        return commonTradeMapper.selectOne(sqlQuery);
    }

    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE, routingKey = "commontrade.paid", body = "#trade.id")
    public void updateCommonTradeAsPaid(CommonTrade trade, String transactionId, long payTime) {
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("payTime", payTime).setLiteral("outTradeNo", transactionId)
                                             .setLiteral("tradeStatus", TradeStatus.PAID.getIntValue())
                                             .whereEquals("id", trade.getId()).andEquals("tradeNo", trade.getTradeNo())
                                             .andEquals("tradeStatus", TradeStatus.UNPAID);
        int count = commonTradeMapper.update(sqlUpdate, null);
        if (count != 1) {
            throw new IllegalStateException("update common trade as paid error");
        }
    }
}
