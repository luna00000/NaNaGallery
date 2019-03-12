package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.constant.RefundStatus;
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

    public void update(RefundTrade refundTrade, String... fields) {
        SqlUpdate sqlUpdate = new SqlUpdate().setFields(fields).whereEquals("id", refundTrade.getId());
        refundTradeMapper.update(sqlUpdate, refundTrade);
    }

    public void updateRefundStatus(String refundNo, RefundStatus status) {
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("refundStatus", status.getIntValue())
                                             .whereEquals("refundNo", refundNo);
        int count = refundTradeMapper.update(sqlUpdate, null);
        if (count != 1) {
            throw new IllegalStateException("update refund status error");
        }
    }
}
