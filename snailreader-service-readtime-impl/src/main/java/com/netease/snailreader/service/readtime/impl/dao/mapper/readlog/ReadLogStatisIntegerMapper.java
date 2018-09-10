package com.netease.snailreader.service.readtime.impl.dao.mapper.readlog;

import com.netease.snailreader.common.component.sql.mapper.PartiallySelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;

/**
 * @author baizhichao
 */
@Table("ReadLogStatis")
public interface ReadLogStatisIntegerMapper extends PartiallySelectCommonMapper<Integer> {
}
