package com.netease.snailreader.service.readtime.impl.dao.mapper.readlog;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.intercept.Interceptable;
import com.netease.snailreader.common.component.intercept.InterceptableComponent;
import com.netease.snailreader.common.component.intercept.prevalid.annotation.NotEmpty;
import com.netease.snailreader.common.component.intercept.split.annotation.SplitParam;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.mapper.PartiallySelectCommonMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * @author baizhichao
 */
public interface ReadLogStatisMapper extends InterceptableComponent, PartiallySelectCommonMapper<ReadLogStatis> {

    @Interceptable
    void addStatis(@NotEmpty @SplitParam @Param("statises") List<ReadLogStatis> statises);

    Integer sumReadTimes(@Param("sqlQuery") SqlQuery sqlQuery);
}
