package com.netease.snailreader.service.readtime.impl.dao.mapper;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.service.readtime.impl.entity.activity.UserGiftCode;

/**
 * @author xuqiang
 */
public interface UserGiftCodeMapper {

    int updateStatus(@Param("giftCode") String giftCode, @Param("status") int status);

    int addCoupon(UserGiftCode userGiftCode);
}
