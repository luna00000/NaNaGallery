package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.Map;

import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.service.readtime.impl.entity.UserBalance;

/**
 * @author baizhichao
 */
public interface UserBalanceMapper {

    int addUserBalance(@Param("userId") long userId, @Param("platform") String platform, @Param("balance") int balance);

    int updateUserBalance(@Param("userId") long userId, @Param("platform") String platform,
                          @Param("oldBalance") int oldBalance, @Param("newBalance") int newBalance);

    @MapKey("platform")
    Map<String, UserBalance> getPlatformUserBalanceMap(@Param("userId") long userId);
}
