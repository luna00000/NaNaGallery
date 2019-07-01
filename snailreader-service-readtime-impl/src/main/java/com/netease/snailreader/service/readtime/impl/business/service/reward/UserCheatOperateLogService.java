package com.netease.snailreader.service.readtime.impl.business.service.reward;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.service.readtime.impl.constant.reward.CheatOperateStatus;
import com.netease.snailreader.service.readtime.impl.dao.mapper.reward.UserCheatOperateLogMapper;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserCheatOperateLog;

@Service
public class UserCheatOperateLogService {

    private static final SqlInsert SQL_INSERT = new SqlInsert()
            .mappingAllFields(UserCheatOperateLog.class, "id", "createTime").mappingLiteral("id", "seq")
            .mappingLiteral("createTime", "UNIX_TIMESTAMP()*1000");

    @Autowired
    private UserCheatOperateLogMapper userCheatOperateLogMapper;

    public void insert(long cheatRecordId, String operator, String remark, String message, CheatOperateStatus status) {
        UserCheatOperateLog log = new UserCheatOperateLog();
        log.setCheatRecordId(cheatRecordId);
        log.setMessage(message);
        log.setOperator(operator);
        log.setRemark(remark);
        log.setStatus(status);
        userCheatOperateLogMapper.insertOne(SQL_INSERT, log);
    }
}
