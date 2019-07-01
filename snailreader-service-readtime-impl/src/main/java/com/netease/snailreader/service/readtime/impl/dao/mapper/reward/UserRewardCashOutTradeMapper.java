package com.netease.snailreader.service.readtime.impl.dao.mapper.reward;

import com.netease.snailreader.common.component.sql.mapper.CommonMapper;
import com.netease.snailreader.common.component.sql.mapper.PartiallySelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.reward.UserRewardCashOutTrade;

@Table("Trace_UserRewardCashOutTrade")
public interface UserRewardCashOutTradeMapper extends CommonMapper<UserRewardCashOutTrade>, PartiallySelectCommonMapper<UserRewardCashOutTrade> {
}
