package com.netease.snailreader.service.readtime.impl.business.service.activity;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.dao.mapper.activity.UserActivityRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserActivityRecord;

/**
 * Created On 08/09 2017
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
public class UserActivityRecordService {

    @Autowired
    private UserActivityRecordMapper userActivityRecordMapper;

    private static final SqlInsert SQL_INSERT = new SqlInsert().mappingAllFields(UserActivityRecord.class, "id")
                                                               .mappingLiteral("Id", "seq");

    public void add(UserActivityRecord record) {
        userActivityRecordMapper.insertOne(SQL_INSERT, record);
    }

    public int count(SqlQuery sqlQuery) {
        return userActivityRecordMapper.count(sqlQuery);
    }
}
