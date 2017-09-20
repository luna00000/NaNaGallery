package com.netease.snailreader.service.readtime.impl.dao.mapper;

import org.apache.ibatis.annotations.Param;

/**
 * @author hzbaizhichao
 */
public interface UserAccountMapper {

    Long getDeviceUserId(@Param("deviceId") String deviceId);
}
