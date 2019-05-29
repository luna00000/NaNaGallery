package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserCoinGrantMapper;
import com.netease.snailreader.service.readtime.impl.entity.UserCoinGrant;

@Service
public class UserCoinGrantService {

    @Autowired
    private UserCoinGrantMapper userCoinGrantMapper;

    private static final SqlInsert SQL_INSERT = new SqlInsert()
            .mappingAllFields(UserCoinGrant.class, "id", "createTime").mappingLiteral("id", "seq")
            .mappingLiteral("createTime", "unix_timestamp()*1000");

    public void insert(UserCoinGrant grant) {
        userCoinGrantMapper.insertOne(SQL_INSERT, grant);
    }

    public int count(SqlQuery sqlQuery) {
        return userCoinGrantMapper.count(sqlQuery);
    }
}
