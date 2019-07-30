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

    public PayInspire getInspire(long userId, String token) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andEquals("token", token);
        return getBySqlQuery(sqlQuery);
    }

    private final SqlInsert sqlInsert = new SqlInsert().mappingAllFields(PayInspire.class, "id")
                                                       .mappingLiteral("id", "seq");

    public void addInspire(PayInspire payInspire) {
        payInspireMapper.insertOne(sqlInsert, payInspire);
    }

    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE, routingKey = "payInspire.used", body = "#oriInspire.id")
    public void useInspire(long userId, String token, String relatedId, PayInspire oriInspire) {
        oriInspire.setStatus(1);
        oriInspire.setUpdateTime(System.currentTimeMillis());
        oriInspire.setRelatedId(relatedId);
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("status", "relatedId", "updateTime")
                                             .whereEquals("id", oriInspire.getId()).andEquals("status", 0);
        payInspireMapper.update(sqlUpdate, oriInspire);
    }
}
