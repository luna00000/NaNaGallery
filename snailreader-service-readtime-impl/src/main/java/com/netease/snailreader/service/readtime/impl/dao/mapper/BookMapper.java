package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.intercept.InterceptableComponent;
import com.netease.snailreader.common.component.intercept.merge.annotation.MergeCollection;
import com.netease.snailreader.common.component.intercept.merge.annotation.MergeMap;
import com.netease.snailreader.common.component.intercept.prevalid.annotation.NotEmpty;
import com.netease.snailreader.common.component.intercept.split.annotation.SplitParam;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.mapper.UpdateCommonMapper;
import com.netease.snailreader.service.readtime.impl.entity.Book;
import com.netease.snailreader.service.readtime.impl.entity.KeyValueEntry;

public interface BookMapper extends InterceptableComponent, UpdateCommonMapper<Book> {

    List<Book> getBookByPageQuery(SqlPageQuery sqlPageQuery);

    @MapKey("bookId")
    @MergeMap
    Map<Long, Book> getBooks(@NotEmpty @SplitParam @Param("bookIds") Collection<Long> bookIds);

    @MergeCollection
    List<KeyValueEntry<String, Integer>> getBookPrices(
            @NotEmpty @SplitParam @Param("bookUuids") Collection<String> bookUuids);
}
