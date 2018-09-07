package com.netease.snailreader.service.readtime.impl.dao.mapper.readlog;

import com.netease.snailreader.common.component.sql.mapper.InsertCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.PartiallySelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * @author baizhichao
 */
@Table("ReadLogStatis")
public interface ReadLogStatisMapper extends InsertCommonMapper<ReadLogStatis>, PartiallySelectCommonMapper<ReadLogStatis> {
}
