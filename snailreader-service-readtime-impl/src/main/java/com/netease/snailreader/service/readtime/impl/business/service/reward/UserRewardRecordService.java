package com.netease.snailreader.service.readtime.impl.business.service.reward;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.dao.mapper.reward.UserRewardRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardRecord;

@Service
public class UserRewardRecordService {

    @Autowired
    private UserRewardRecordMapper userRewardRecordMapper;

    private static final SqlInsert SQL_INSERT = new SqlInsert().mappingAllFields(UserRewardRecord.class, "id")
                                                               .mappingLiteral("id", "seq");

    public void insert(UserRewardRecord record) {
        userRewardRecordMapper.insertOne(SQL_INSERT, record);
    }

    public int update(SqlUpdate sqlUpdate, UserRewardRecord record) {
        return userRewardRecordMapper.update(sqlUpdate, record);
    }

    public int count(SqlQuery sqlQuery) {
        return userRewardRecordMapper.count(sqlQuery);
    }

    public List<UserRewardRecord> selectListNoLimit(SqlQuery sqlQuery) {
        return userRewardRecordMapper.selectListNoLimit(sqlQuery);
    }
}
