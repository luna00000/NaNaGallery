package com.netease.snailreader.service.readtime.impl.dao.mapper;

import org.apache.ibatis.annotations.Param;

/**
 * @author hzbaizhichao
 */
public interface IapBindMapper {

    Long getBindUserId(@Param("transactionId") String transactionId);

    int unbindUserId(@Param("transactionId") String transactionId);

    int bindUserId(@Param("transactionId") String transactionId, @Param("bindUserId") long bindUserId);
}
