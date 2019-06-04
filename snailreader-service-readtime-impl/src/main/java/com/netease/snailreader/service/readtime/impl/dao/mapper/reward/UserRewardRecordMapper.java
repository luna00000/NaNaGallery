package com.netease.snailreader.service.readtime.impl.dao.mapper.reward;

import com.netease.snailreader.common.component.sql.mapper.CommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardRecord;

@Table("Trace_UserRewardRecord")
public interface UserRewardRecordMapper extends CommonMapper<UserRewardRecord> {
}
