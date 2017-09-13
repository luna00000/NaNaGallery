package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.Collection;
import java.util.Map;

import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.intercept.InterceptableComponent;
import com.netease.snailreader.common.component.intercept.merge.annotation.MergeMap;
import com.netease.snailreader.common.component.intercept.prevalid.annotation.NotEmpty;
import com.netease.snailreader.common.component.intercept.split.annotation.SplitParam;
import com.netease.snailreader.service.readtime.impl.entity.BookExchangeRecord;

/**
 * @author baizhichao
 */
public interface BookExchangeRecordMapper extends InterceptableComponent {

    int addRecord(BookExchangeRecord record);

    @MapKey("bookId")
    @MergeMap
    Map<Long, BookExchangeRecord> getRecordMap(@Param("userId") long userId,
                                               @NotEmpty @SplitParam @Param("bookIds") Collection<Long> bookIds);
}
