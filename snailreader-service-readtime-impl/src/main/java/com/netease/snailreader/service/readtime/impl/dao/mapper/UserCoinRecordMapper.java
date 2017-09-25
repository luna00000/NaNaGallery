package com.netease.snailreader.service.readtime.impl.dao.mapper;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.service.readtime.impl.entity.UserCoinRecord;

/**
 * @author baizhichao
 */
public interface UserCoinRecordMapper {

    int addRecord(UserCoinRecord record);

    Integer getConvertedTimes(@Param("userId") long userId);
}
