package com.netease.snailreader.service.readtime.impl.business.service.withhold;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.dao.mapper.withhold.UserWithholdRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdRecord;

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

    public int updateCancelUserWithholdRecord(long id, String uncontractText) {
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("uncontractText").whereEquals("contractId", id);
        UserWithholdRecord withholdRecord = new UserWithholdRecord();
        withholdRecord.setContractId(id);
        withholdRecord.setUncontractText(uncontractText);
        return userWithholdRecordMapper.update(sqlUpdate, withholdRecord);
    }
}
