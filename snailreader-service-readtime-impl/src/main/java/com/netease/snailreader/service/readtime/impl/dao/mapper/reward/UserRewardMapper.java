package com.netease.snailreader.service.readtime.impl.dao.mapper.reward;

import com.netease.snailreader.common.component.sql.mapper.CommonMapper;
import com.netease.snailreader.common.component.sql.mapper.PartiallySelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserReward;

@Table("Trace_UserReward")
public interface UserRewardMapper extends CommonMapper<UserReward>, PartiallySelectCommonMapper<UserReward> {
}