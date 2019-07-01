package com.netease.snailreader.service.readtime.impl.business.service.reward;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.dao.mapper.reward.UserCheatRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserCheatRecord;

@Service
public class UserCheatRecordService {

    @Autowired
    private UserCheatRecordMapper userCheatRecordMapper;

    public UserCheatRecord getById(long id) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("id", id);
        return userCheatRecordMapper.selectOne(sqlQuery);
    }

    public void update(UserCheatRecord record) {
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("operator", "remark", "status")
                                             .setLiteral("updateTime", "UNIX_TIMESTAMP()*1000")
                                             .whereEquals("id", record.getId());
        userCheatRecordMapper.update(sqlUpdate, record);
    }
}
