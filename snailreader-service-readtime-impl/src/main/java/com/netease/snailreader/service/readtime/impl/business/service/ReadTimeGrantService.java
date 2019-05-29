package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadTimeGrantMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeGrant;

/**
 * @author baizhichao
 */
@Service
public class ReadTimeGrantService {

    @Autowired
    private ReadTimeGrantMapper readTimeGrantMapper;

    public void addGrant(ReadTimeGrant grant) {
        readTimeGrantMapper.addGrant(grant);
    }

    public int count(SqlQuery sqlQuery) {
        return readTimeGrantMapper.count(sqlQuery);
    }
}