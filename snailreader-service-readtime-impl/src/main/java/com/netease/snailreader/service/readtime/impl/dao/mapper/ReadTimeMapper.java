package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.intercept.InterceptableComponent;
import com.netease.snailreader.common.component.intercept.merge.annotation.MergeMap;
import com.netease.snailreader.common.component.intercept.prevalid.annotation.NotEmpty;
import com.netease.snailreader.common.component.intercept.split.annotation.SplitParam;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeGainWay;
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

    @MergeMap
    @MapKey("relatedId")
    Map<String, ReadTime> getReadTimeMap(@Param("userId") long userId, @Param("gainWay") ReadTimeGainWay gainWay,
                                         @NotEmpty @SplitParam @Param("relatedIds") Collection<String> relatedIds);
}
