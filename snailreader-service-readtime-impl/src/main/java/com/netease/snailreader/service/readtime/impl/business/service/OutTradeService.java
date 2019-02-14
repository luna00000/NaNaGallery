package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.dao.mapper.OutTradeMapper;
import com.netease.snailreader.service.readtime.impl.entity.OutTrade;

/**
 * @author xuqiang
 */
@Service
public class OutTradeService {

    @Autowired
    private OutTradeMapper outTradeMapper;

    public int insert(OutTrade outTrade) {
        SqlInsert sqlInsert = new SqlInsert().mappingAllFields(OutTrade.class, "id").mappingLiteral("id", "seq");
        return outTradeMapper.insertOne(sqlInsert, outTrade);
    }

    public void updateOutTradeAsFinished(String partnerId, String outTradeNo, long userId) {
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("tradeStatus", TradeStatus.PAID.getIntValue())
                                             .whereEquals("outTradeNo", outTradeNo).andEquals("partnerId", partnerId)
                                             .andEquals("userId", userId)
                                             .andEquals("tradeStatus", TradeStatus.PRE_PAID.getIntValue());
        int count = outTradeMapper.update(sqlUpdate, null);
        if (count != 1) {
            throw new IllegalStateException(
                    "update out trade as finished error, partnerId: " + partnerId + ", outTradeNo: " + outTradeNo);
        }
    }
}
