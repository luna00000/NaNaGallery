package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.Collection;
import java.util.Map;

import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.intercept.InterceptableComponent;
import com.netease.snailreader.common.component.intercept.merge.annotation.MergeMap;
import com.netease.snailreader.common.component.intercept.prevalid.annotation.NotEmpty;
import com.netease.snailreader.common.component.intercept.split.annotation.SplitParam;
import com.netease.snailreader.common.component.sql.mapper.PartiallySelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.User;

/**
 * @author hzbaizhichao
 */
@Table("User")
public interface UserMapper extends InterceptableComponent, PartiallySelectCommonMapper<Long> {

    @MapKey("userId")
    @MergeMap
    Map<Long, User> getUserMap(@NotEmpty @SplitParam @Param("userIds") Collection<Long> userIds);
}
