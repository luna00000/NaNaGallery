package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.intercept.InterceptableComponent;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;

/**
 * @author baizhichao
 */
public interface ReadTimeMapper extends InterceptableComponent {

    int addReadTime(ReadTime readTime);

    Integer sumReadTimesBySqlQuery(@Param("sqlQuery") SqlQuery sqlQuery);

    List<ReadTime> getByPageQuery(SqlPageQuery sqlPageQuery);

    int countBySqlQuery(@Param("sqlQuery") SqlQuery sqlQuery);

    ReadTime getBySqlQuery(@Param("sqlQuery") SqlQuery sqlQuery);
}
