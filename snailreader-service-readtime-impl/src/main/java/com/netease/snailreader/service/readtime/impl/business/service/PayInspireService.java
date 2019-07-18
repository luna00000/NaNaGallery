package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.message.SendMessage;
import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.dao.mapper.PayInspireMapper;
import com.netease.snailreader.service.readtime.impl.entity.PayInspire;

/**
 * @author baizhichao
 */
@Service
public class PayInspireService {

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

    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE, routingKey = "payInspire.used", body = "#returnValue.id")
    public PayInspire useInspire(long userId, String token, String relatedId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andEquals("token", token);
        PayInspire payInspire = getBySqlQuery(sqlQuery);
        if (payInspire == null || payInspire.isUsed()) {
            return null;
        }

        payInspire.setStatus(1);
        payInspire.setUpdateTime(System.currentTimeMillis());
        payInspire.setRelatedId(relatedId);
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("status", "relatedId", "updateTime")
                                             .whereEquals("id", payInspire.getId()).andEquals("status", 0);
        payInspireMapper.update(sqlUpdate, payInspire);
        return payInspire;
    }
}
