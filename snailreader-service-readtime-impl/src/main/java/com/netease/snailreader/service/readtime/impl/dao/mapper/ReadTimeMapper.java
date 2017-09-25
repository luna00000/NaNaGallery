package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.Collection;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.intercept.InterceptableComponent;
import com.netease.snailreader.common.component.intercept.merge.annotation.MergeCollection;
import com.netease.snailreader.common.component.intercept.prevalid.annotation.NotEmpty;
import com.netease.snailreader.common.component.intercept.split.annotation.SplitParam;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.entity.KeyValueEntry;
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

    @MergeCollection
    List<KeyValueEntry<Long, Long>> maxEndTimeGroupByUser(@Param("sqlQuery") SqlQuery sqlQuery,
                                                          @NotEmpty @SplitParam @Param("userIds")
                                                                  Collection<Long> userIds);
}
