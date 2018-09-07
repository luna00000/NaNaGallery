package com.netease.snailreader.service.readtime.impl.dao.mapper.readlog;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.mapper.DeleteCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.InsertCommonMapper;
import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * @author baizhichao
 */
@Table("ReadLog")
public interface ReadLogMapper extends InsertCommonMapper<ReadLog>, SelectCommonMapper<ReadLog>, DeleteCommonMapper<ReadLog> {

    List<ReadLogStatis> getStatises(@Param("sqlQuery") SqlQuery sqlQuery);
}
