package com.netease.snailreader.service.readtime.impl.dao.mapper;

import com.netease.snailreader.common.component.sql.mapper.PartiallySelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.UserDevice;

@Table("UserDevice")
public interface UserDeviceMapper extends PartiallySelectCommonMapper<UserDevice> {
}
