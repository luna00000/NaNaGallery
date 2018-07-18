package com.netease.snailreader.service.readtime.impl.dao.mapper.freelocation;

import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;

@Table("Def_FreeLocation")
public interface FreeLocationMapper extends SelectCommonMapper<FreeLocation> {

}
