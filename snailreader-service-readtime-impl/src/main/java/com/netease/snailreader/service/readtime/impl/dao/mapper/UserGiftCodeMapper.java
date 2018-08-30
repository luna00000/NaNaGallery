package com.netease.snailreader.service.readtime.impl.dao.mapper;

import org.apache.ibatis.annotations.Param;

/**
 * @author xuqiang
 */
public interface UserGiftCodeMapper {

    int updateStatus(@Param("giftCode") String giftCode, @Param("status") int status);

}
