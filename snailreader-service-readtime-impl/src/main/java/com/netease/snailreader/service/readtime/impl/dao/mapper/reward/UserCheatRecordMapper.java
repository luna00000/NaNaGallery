package com.netease.snailreader.service.readtime.impl.dao.mapper.reward;

import com.netease.snailreader.common.component.sql.mapper.CommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserCheatRecord;

@Table("Trace_UserCheatRecord")
public interface UserCheatRecordMapper extends CommonMapper<UserCheatRecord> {
}
