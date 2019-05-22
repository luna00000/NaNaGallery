package com.netease.snailreader.service.readtime.impl.dao.mapper;

import com.netease.snailreader.common.component.sql.mapper.CommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.UserCoinGrant;

@Table("UserCoinGrant")
public interface UserCoinGrantMapper extends CommonMapper<UserCoinGrant> {
}
