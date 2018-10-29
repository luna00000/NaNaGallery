package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserGiftCodeGrantMapper;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserGiftCodeGrant;

@Service
public class UserGiftCodeGrantService {

    @Autowired
    private UserGiftCodeGrantMapper userGiftCodeGrantMapper;

    public static final SqlInsert sqlInsert = new SqlInsert().mappingAllFields(UserGiftCodeGrant.class, "id")
                                                             .mappingLiteral("id", "seq");

    public void insert(UserGiftCodeGrant grant) {
        grant.setCreateTime(System.currentTimeMillis());
        userGiftCodeGrantMapper.insertOne(sqlInsert, grant);
    }
}
