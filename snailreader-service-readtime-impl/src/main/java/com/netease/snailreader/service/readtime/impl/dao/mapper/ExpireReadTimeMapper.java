package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.Collection;
import java.util.Map;

import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.intercept.InterceptableComponent;
import com.netease.snailreader.common.component.intercept.merge.annotation.MergeMap;
import com.netease.snailreader.common.component.intercept.prevalid.annotation.NotEmpty;
import com.netease.snailreader.common.component.intercept.split.annotation.SplitParam;
import com.netease.snailreader.service.readtime.impl.entity.ExpireReadTime;

/**
 * @author baizhichao
 */
public interface ExpireReadTimeMapper extends InterceptableComponent {

    int addExpireReadTime(@Param("userId") long userId, @Param("platform") String platform,
                          @Param("expireTime") long expireTime);

    int updateExpireReadTime(@Param("userId") long userId, @Param("platform") String platform,
                             @Param("oldExpireTime") long oldExpireTime, @Param("newExpireTime") long newExpireTime);

    @MapKey("platform")
    Map<String, ExpireReadTime> getPlatformExpireReadTimeMap(@Param("userId") long userId);

    @MapKey("userId")
    @MergeMap
    Map<Long, ExpireReadTime> getUserExpireReadTimeMap(@NotEmpty @SplitParam @Param("userIds") Collection<Long> userIds,
                                                       @Param("platform") String platform);
}
