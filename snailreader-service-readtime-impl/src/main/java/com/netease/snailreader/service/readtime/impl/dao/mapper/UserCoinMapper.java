package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.service.readtime.impl.entity.UserCoin;

/**
 * @author baizhichao
 */
public interface UserCoinMapper {
    int addUserCoin(@Param("userId") long userId, @Param("platform") String platform, @Param("coinType") int coinType,
                    @Param("coins") int coins);

    int updateUserCoin(@Param("userId") long userId, @Param("platform") String platform,
                       @Param("coinType") int coinType, @Param("oldCoins") int oldCoins,
                       @Param("newCoins") int newCoins);

    List<UserCoin> getUserCoins(@Param("userId") long userId);
}
