package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.Collection;
import java.util.Map;

import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.intercept.InterceptableComponent;
import com.netease.snailreader.common.component.intercept.merge.annotation.MergeMap;
import com.netease.snailreader.common.component.intercept.prevalid.annotation.NotEmpty;
import com.netease.snailreader.common.component.intercept.split.annotation.SplitParam;
import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;

/**
 * @author baizhichao
 */
@Table("ReadTimeGood")
public interface ReadTimeGoodMapper extends SelectCommonMapper<ReadTimeGood>, InterceptableComponent {
    
    @MapKey("goodId")
    @MergeMap
    Map<Long, ReadTimeGood> queryByIds(@NotEmpty @SplitParam @Param("goodIds") Collection<Long> goodIds);
}
