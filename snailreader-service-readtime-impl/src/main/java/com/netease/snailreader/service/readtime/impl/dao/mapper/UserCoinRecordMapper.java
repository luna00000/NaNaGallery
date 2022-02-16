package com.netease.snailreader.service.readtime.impl.dao.mapper;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.impl.entity.UserCoinRecord;

/**
 * @author baizhichao
 */
@Table("UserCoinRecord")
public interface UserCoinRecordMapper extends SelectCommonMapper<UserCoinRecord> {

    int addRecord(UserCoinRecord record);

    Integer getConvertedTimes(@Param("userId") long userId);

    Integer getConvertedTimesByRange(@Param("userId") long userId, @Param("fromTime") long fromTime,
                                     @Param("toTime") long toTime);

    //不包含永不过期的蜗牛壳
    Integer sumInFreeCoins(@Param("userId") long userId, @Param("platform") String platform,
                           @Param("beforeTime") long beforeTime);

    //不包含永不过期的蜗牛壳
    Integer sumOutFreeCoins(@Param("userId") long userId, @Param("platform") String platform,
                            @Param("beforeTime") long beforeTime);
}
