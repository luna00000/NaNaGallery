package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.constant.OutTradeStatus;
import com.netease.snailreader.service.readtime.impl.dao.mapper.OutTradeMapper;
import com.netease.snailreader.service.readtime.impl.entity.OutTrade;

/**
 * @author xuqiang
 */
@Service
public class OutTradeService {

    @Autowired
    private OutTradeMapper outTradeMapper;

    public int addOutTrade(OutTrade outTrade) {
        return outTradeMapper.addOutTrade(outTrade);
    }

    public OutTrade selectOne(SqlQuery sqlQuery) {
        return outTradeMapper.partiallySelectOne(sqlQuery);
    }

    public List<OutTrade> selectList(SqlQuery sqlQuery) {
        return outTradeMapper.partiallySelectListNoLimit(sqlQuery);
    }

    public void updatePostpone(OutTrade outTrade) {
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("userId", "tradeStatus", "payTime")
                                             .whereEquals("id", outTrade.getId())
                                             .andEquals("tradeStatus", OutTradeStatus.POSTPONE.getIntValue());
        int count = outTradeMapper.update(sqlUpdate, outTrade);
        if (count != 1) {
            throw new IllegalStateException("update postpone error, updated count: " + count);
        }
    }
}
