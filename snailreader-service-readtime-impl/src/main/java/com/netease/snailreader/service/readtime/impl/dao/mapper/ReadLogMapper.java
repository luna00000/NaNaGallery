package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.intercept.InterceptableComponent;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.mapper.InsertCommonMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * @author baizhichao
 */
public interface ReadLogMapper extends InterceptableComponent, InsertCommonMapper<ReadLog> {

    int countBySqlQuery(@Param("sqlQuery") SqlQuery sqlQuery);

    int restoreReadLog(@Param("userId") long userId, @Param("createTime") long createTime);

    Integer sumReadTimesBySqlQuery(@Param("sqlQuery") SqlQuery sqlQuery);

    Integer sumEffectiveReadTimesBySqlQuery(@Param("sqlQuery") SqlQuery sqlQuery);

    Integer sumReadWordsBySqlQuery(@Param("sqlQuery") SqlQuery sqlQuery);

    List<Long> getUserIdByPageQuery(SqlPageQuery sqlPageQuery);

    List<Long> getBookIdByPageQuery(SqlPageQuery sqlPageQuery);

    List<ReadLogStatis> getStatises(@Param("sqlQuery") SqlQuery sqlQuery);
}
