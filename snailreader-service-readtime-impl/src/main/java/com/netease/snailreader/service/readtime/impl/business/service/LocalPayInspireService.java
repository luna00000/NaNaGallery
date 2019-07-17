package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.dao.mapper.PayInspireMapper;
import com.netease.snailreader.service.readtime.impl.entity.PayInspire;

/**
 * @author baizhichao
 */
@Service
public class LocalPayInspireService {

    @Autowired
    private PayInspireMapper payInspireMapper;

    public PayInspire getBySqlQuery(SqlQuery sqlQuery) {
        return payInspireMapper.selectOne(sqlQuery);
    }

    private final SqlInsert sqlInsert = new SqlInsert().mappingAllFields(PayInspire.class, "id")
                                                       .mappingLiteral("id", "seq");

    public void addInspire(PayInspire payInspire) {
        payInspireMapper.insertOne(sqlInsert, payInspire);
    }
}
