package com.netease.snailreader.service.readtime.impl.dao.mapper;

import org.apache.ibatis.annotations.Param;

/**
 * @author hzjinxudong
 */
public interface UserPropertiesMapper {

    int addUserProperty(@Param("userId") long userId, @Param("name") String propertyName, @Param("value") String value);

    String getUserProperty(@Param("userId") long userId, @Param("name") String propertyName);

    int incrementUserProperty(@Param("userId") long userId, @Param("name") String propertyName);

    int decrementUserProperty(@Param("userId") long userId, @Param("name") String propertyName);
}
