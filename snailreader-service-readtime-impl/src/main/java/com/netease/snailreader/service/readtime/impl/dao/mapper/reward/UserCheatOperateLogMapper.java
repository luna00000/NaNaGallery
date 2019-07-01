package com.netease.snailreader.service.readtime.impl.dao.mapper.reward;

import com.netease.snailreader.common.component.sql.mapper.CommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserCheatOperateLog;

@Table("Trace_UserCheatOperateLog")
public interface UserCheatOperateLogMapper extends CommonMapper<UserCheatOperateLog> {
}
