package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserWithholdRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.UserWithholdRecord;

/**
 * @author xuqiang
 */
@Service
public class UserWithholdRecordService {

    @Autowired
    private UserWithholdRecordMapper userWithholdRecordMapper;

    public int addUserWithholdRecord(UserWithholdRecord record) {
        SqlInsert sqlInsert = new SqlInsert().mappingAllFields(UserWithholdRecord.class, "uncontractText");
        return userWithholdRecordMapper.insertOne(sqlInsert, record);
    }

    public int updateCancelUserWithholdRecord(long id, long userId, String uncontractText) {
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("uncontractText", uncontractText).whereEquals("contractId", id)
                                             .andEquals("userId", userId);
        return userWithholdRecordMapper.update(sqlUpdate, null);
    }
}
