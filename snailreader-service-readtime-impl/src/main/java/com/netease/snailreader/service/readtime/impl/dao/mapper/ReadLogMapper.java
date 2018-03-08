package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.Collection;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.intercept.InterceptableComponent;
import com.netease.snailreader.common.component.intercept.merge.annotation.MergeNumber;
import com.netease.snailreader.common.component.intercept.prevalid.annotation.NotEmpty;
import com.netease.snailreader.common.component.intercept.split.annotation.SplitParam;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.mapper.PartiallySelectCommonMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * @author baizhichao
 */
public interface ReadLogMapper extends InterceptableComponent, PartiallySelectCommonMapper<ReadLog> {

    int countBySqlQuery(@Param("sqlQuery") SqlQuery sqlQuery);

    int restoreReadLog(@Param("userId") long userId, @Param("createTime") long createTime);

    @MergeNumber
    int addReadLog(@Param("userId") long userId, @NotEmpty @SplitParam @Param("readLogs") Collection<ReadLog> readLogs);

    Integer sumReadTimesBySqlQuery(@Param("sqlQuery") SqlQuery sqlQuery);

    Integer sumEffectiveReadTimesBySqlQuery(@Param("sqlQuery") SqlQuery sqlQuery);

    Integer sumReadWordsBySqlQuery(@Param("sqlQuery") SqlQuery sqlQuery);

    List<Long> getUserIdByPageQuery(SqlPageQuery sqlPageQuery);

    List<Long> getBookIdByPageQuery(SqlPageQuery sqlPageQuery);

    List<ReadLogStatis> getStatises(@Param("sqlQuery") SqlQuery sqlQuery);
}
