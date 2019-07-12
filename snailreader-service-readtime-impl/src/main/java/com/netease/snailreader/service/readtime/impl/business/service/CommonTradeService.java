package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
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
}
