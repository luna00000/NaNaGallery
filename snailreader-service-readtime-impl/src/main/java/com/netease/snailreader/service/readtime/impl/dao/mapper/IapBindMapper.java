package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.service.readtime.impl.entity.IapBind;

/**
 * @author hzbaizhichao
 */
public interface IapBindMapper {

    List<IapBind> getByPageQuery(SqlPageQuery sqlPageQuery);

    List<String> getBindTransactionIds(@Param("bindUserId") long bindUserId);

    Long getBindUserId(@Param("transactionId") String transactionId);

    int unbindUserId(@Param("transactionId") String transactionId);

    int bindUserId(@Param("transactionId") String transactionId, @Param("bindUserId") long bindUserId);
}
