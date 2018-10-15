package com.netease.snailreader.service.readtime.impl.dao.mapper.readlog;

import com.netease.snailreader.common.component.sql.mapper.DeleteCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.InsertCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;

/**
 * @author baizhichao
 */
@Table("ReadLog")
public interface ReadLogMapper extends InsertCommonMapper<ReadLog>, SelectCommonMapper<ReadLog>, DeleteCommonMapper<ReadLog> {
}
