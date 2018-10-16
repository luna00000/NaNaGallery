package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeTrade;

/**
 * @author baizhichao
 */
public interface ReadTimeTradeMapper {

    int addReadTimeTrade(ReadTimeTrade trade);

    ReadTimeTrade getTradeByTradeNo(@Param("tradeNo") String tradeNo);

    int updateReadTimeTradeAsPaid(@Param("tradeId") long tradeId, @Param("payTime") long payTime);

    List<ReadTimeTrade> getByPageQuery(SqlPageQuery sqlPageQuery);

    int updateTradeAsClosed(@Param("tradeId") long tradeId);

    ReadTimeTrade getLastWithholdTrade(@Param("userId") long userid);
}
