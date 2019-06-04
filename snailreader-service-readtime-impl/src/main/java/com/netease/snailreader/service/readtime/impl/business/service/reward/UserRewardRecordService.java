package com.netease.snailreader.service.readtime.impl.business.service.reward;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.dao.mapper.reward.UserRewardRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardRecord;

@Service
public class UserRewardRecordService {

    @Autowired
    private UserRewardRecordMapper userRewardRecordMapper;

    private static final SqlInsert SQL_INSERT = new SqlInsert()
            .mappingAllFields(UserRewardRecord.class, "id", "createTime").mappingLiteral("id", "seq")
            .mappingLiteral("createTime", "UNIX_TIMESTAMP()*1000");

    public void insert(UserRewardRecord record) {
        userRewardRecordMapper.insertOne(SQL_INSERT, record);
    }

    public int count(SqlQuery sqlQuery) {
        return userRewardRecordMapper.count(sqlQuery);
    }
}
