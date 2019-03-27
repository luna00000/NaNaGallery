package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.constant.RefundStatus;
import com.netease.snailreader.service.readtime.impl.constant.RefundType;
import com.netease.snailreader.service.readtime.impl.dao.mapper.RefundTradeMapper;
import com.netease.snailreader.service.readtime.impl.entity.RefundTrade;

/**
 * @author xuqiang
 * @since 2019-03-07
 */
@Service
public class RefundTradeService {

    @Autowired
    private RefundTradeMapper refundTradeMapper;

    public void insert(RefundTrade refundTrade) {
        SqlInsert sqlInsert = new SqlInsert().mappingAllFields(RefundTrade.class, "id").mappingLiteral("id", "seq");
        int count = refundTradeMapper.insertOne(sqlInsert, refundTrade);
        if (count != 1) {
            throw new IllegalStateException("insert refundTrade error");
        }
    }

    public RefundTrade getRefundTrade(String refundNo, String tradeNo) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("refundNo", refundNo).andEquals("tradeNo", tradeNo);
        return refundTradeMapper.selectOne(sqlQuery);
    }

    public void update(RefundTrade refundTrade, String... fields) {
        SqlUpdate sqlUpdate = new SqlUpdate().setFields(fields).whereEquals("id", refundTrade.getId());
        refundTradeMapper.update(sqlUpdate, refundTrade);
    }

    public int updateByRefundNo(RefundTrade refundTrade, String... fields) {
        SqlUpdate sqlUpdate = new SqlUpdate().setFields(fields).whereEquals("refundNo", refundTrade.getRefundNo());
        return refundTradeMapper.update(sqlUpdate, refundTrade);
    }

    public boolean notRefunded(long userId, String tradeNo) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andEquals("tradeNo", tradeNo)
                                          .andEquals("refundType", RefundType.ORDER_CANCEL)
                                          .andEquals("refundStatus", RefundStatus.SUCCESS);
        return refundTradeMapper.count(sqlQuery) == 0;
    }
}
