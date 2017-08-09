package com.netease.snailreader.service.readtime.impl.dao.mapper;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.service.readtime.impl.constant.PropertyName;

/**
 * @author hzjinxudong
 */
public interface UserPropertiesMapper {

    int addUserProperty(@Param("userId") long userId, @Param("name") PropertyName propertyName,
                        @Param("value") String value);

    String getUserProperty(@Param("userId") long userId, @Param("name") PropertyName propertyName);

    int incrementUserProperty(@Param("userId") long userId, @Param("name") PropertyName propertyName);

    int decrementUserProperty(@Param("userId") long userId, @Param("name") PropertyName propertyName);
}
