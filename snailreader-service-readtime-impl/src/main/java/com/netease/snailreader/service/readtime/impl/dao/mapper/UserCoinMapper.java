package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.Map;

import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.service.readtime.impl.entity.UserCoin;

/**
 * @author baizhichao
 */
public interface UserCoinMapper {
    int addUserCoin(@Param("userId") long userId, @Param("platform") String platform, @Param("coins") int coins);

    int updateUserCoin(@Param("userId") long userId, @Param("platform") String platform,
                       @Param("oldCoins") int oldCoins, @Param("newCoins") int newCoins);

    @MapKey("platform")
    Map<String, UserCoin> getPlatformUserCoinMap(@Param("userId") long userId);
}
