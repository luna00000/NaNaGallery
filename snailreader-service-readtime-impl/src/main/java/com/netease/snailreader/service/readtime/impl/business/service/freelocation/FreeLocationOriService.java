package com.netease.snailreader.service.readtime.impl.business.service.freelocation;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.cache.annotation.SingleCache;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.FreeLocationType;
import com.netease.snailreader.service.readtime.impl.dao.mapper.freelocation.FreeLocationMapper;

@Service
public class FreeLocationOriService {

    @Autowired
    private FreeLocationMapper freeLocationMapper;

    @SingleCache(namespace = "freeLocation",
                 condition = CommonConfig.SPEL.PRODUCT_MODE,
                 expireSeconds = DateConstants.SECONDS_PER_MINUTE,
                 key = "'v1'")
    public List<FreeLocation> getLocations() {
        long time = System.currentTimeMillis();
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("Status", 0).andLessThan("StartTime", time).and().leftBracket()
                .whereGreaterThanEquals("EndTime", time).orLessThanEquals("EndTime", 0).rightBracket().orderAsc("Type");
        return getBySqlQuery(sqlQuery);
    }

    public List<FreeLocation> getTypeLocations(FreeLocationType type) {
        long time = System.currentTimeMillis();
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("Status", 0).andEquals("Type", type).andLessThan("StartTime", time).and().leftBracket()
                .whereGreaterThanEquals("EndTime", time).orLessThanEquals("EndTime", 0).rightBracket();
        return getBySqlQuery(sqlQuery);
    }
    
    public FreeLocation selectValidOne(Long id) {
        long time = System.currentTimeMillis();
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("Id", id).andEquals("Status", 0).andLessThan("StartTime", time).and().leftBracket()
                .whereGreaterThanEquals("EndTime", time).orLessThanEquals("EndTime", 0).rightBracket();
        return freeLocationMapper.selectOne(sqlQuery);
    }
    
    public FreeLocation selectById(Long id) {
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("Id", id);
        return freeLocationMapper.selectOne(sqlQuery);
    }

    public List<FreeLocation> getBySqlQuery(SqlQuery query) {
        return freeLocationMapper.selectListNoLimit(query);
    }
    
}
